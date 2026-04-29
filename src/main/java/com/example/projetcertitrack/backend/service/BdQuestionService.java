package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ImportResponse;
import com.example.projetcertitrack.backend.dto.QuestionImportDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.BdQuestionRepository;
//import com.example.projetcertitrack.backend.repository.CategorieQuestionRepository;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.QuestionEpreuveRepository;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BdQuestionService {

    private final BdQuestionRepository questionRepo;
    private final ModuleRepository moduleRepo;
    private final QuestionEpreuveRepository questionEpreuveRepository;

    @Transactional
    public ImportResponse importQuestionsExcel(MultipartFile file, Long moduleId) throws Exception {
        ImportResponse response = new ImportResponse();
        boolean isBehavioral = (moduleId == null || moduleId == 0);

        Module currentModule = isBehavioral ? null : moduleRepo.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            int rowNumber = 0;
            while (rows.hasNext()) {
                Row currentRow = rows.next();
                rowNumber++;

                if (rowNumber == 1) continue;

                try {
                    String texte = getCellValue(currentRow.getCell(0));
                    if (texte == null || texte.isEmpty()) continue;

                    BdQuestion question;
                    if (isBehavioral) {
                        question = questionRepo.findByTexteAndNature(texte.trim(), NatureQuestion.comportementale)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.comportementale);
                    } else {
                        question = questionRepo.findByTexteAndModule(texte.trim(), currentModule)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.technique);
                        question.setModule(currentModule);
                    }

                    question.setTexte(texte.trim());
                    question.setImage(getCellValue(currentRow.getCell(1)));

                    String noteStr = getCellValue(currentRow.getCell(2));
                    question.setNote(noteStr != null ? Float.parseFloat(noteStr.replace(',', '.')) : 0.0f);

                    String diff = getCellValue(currentRow.getCell(3));
                    question.setDifficultee(Difficultee.valueOf(diff.toLowerCase().trim()));

                    String typeStr = getCellValue(currentRow.getCell(4));
                    question.setType(typeQuestion.valueOf(typeStr.trim()));

                    if (question.getReponses() != null) question.getReponses().clear();
                    else question.setReponses(new ArrayList<>());

                    String reponsesRaw = getCellValue(currentRow.getCell(5));
                    if (reponsesRaw != null && !reponsesRaw.isEmpty()) {
                        String[] items = reponsesRaw.split(";");
                        for (String item : items) {
                            String[] parts = item.split("\\|");
                            if (parts.length >= 2) {
                                BdReponse rep = BdReponse.builder()
                                        .texte(parts[0].trim())
                                        .score(Float.parseFloat(parts[1].trim()))
                                        .question(question)
                                        .build();
                                question.getReponses().add(rep);
                            }
                        }
                    }

                    questionRepo.save(question);
                    response.setSuccessCount(response.getSuccessCount() + 1);

                } catch (Exception e) {
                    response.addIgnoredLine(rowNumber);
                }
            }
        }
        return response;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }

    /*@Transactional
    public ImportResponse importQuestions(MultipartFile file, Long moduleId) throws Exception {
        ImportResponse response = new ImportResponse();
        int currentLine = 1;
        boolean isBehavioral = (moduleId == null || moduleId == 0);

        Module currentModule = null;
        if (!isBehavioral) {
            currentModule = moduleRepo.findById(moduleId)
                    .orElseThrow(() -> new RuntimeException("Module technique non trouvé pour l'ID : " + moduleId));
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CsvToBean<QuestionImportDTO> csvToBean = new CsvToBeanBuilder<QuestionImportDTO>(reader)
                    .withType(QuestionImportDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withSeparator(',')
                    .build();

            for (QuestionImportDTO dto : csvToBean.parse()) {
                currentLine++;
                try {
                    BdQuestion question;
                    if (isBehavioral) {
                        question = questionRepo.findByTexteAndNature(dto.getTexte().trim(), NatureQuestion.comportementale)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.comportementale);
                        question.setModule(null);
                    } else {
                        question = questionRepo.findByTexteAndModule(dto.getTexte().trim(), currentModule)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.technique);
                        question.setModule(currentModule);
                    }

                    question.setTexte(dto.getTexte().trim());
                    question.setImage(dto.getImage());

                    question.setDifficultee(Difficultee.valueOf(dto.getDifficultee().toLowerCase().trim()));
                    question.setType(typeQuestion.valueOf(dto.getType().trim()));

                    if (dto.getNote() != null && !dto.getNote().isEmpty()) {
                        String noteValue = dto.getNote().replace(',', '.').trim();
                        question.setNote(Float.parseFloat(noteValue));
                    } else {
                        question.setNote(0.0f);
                    }

                    if (question.getReponses() != null) {
                        question.getReponses().clear();
                    } else {
                        question.setReponses(new ArrayList<>());
                    }

                    if (dto.getReponses() != null && !dto.getReponses().isEmpty()) {
                        String[] items = dto.getReponses().split(";");
                        for (String item : items) {
                            String[] parts = item.split("\\|");
                            if (parts.length >= 2) {
                                BdReponse rep = BdReponse.builder()
                                        .texte(parts[0].trim())
                                        .score(Float.parseFloat(parts[1].trim()))
                                        .question(question)
                                        .build();
                                question.getReponses().add(rep);
                            }
                        }
                    }

                    questionRepo.save(question);
                    response.setSuccessCount(response.getSuccessCount() + 1);

                } catch (Exception e) {
                    System.err.println("Erreur à la ligne " + currentLine + " : " + e.getMessage());
                    response.addIgnoredLine(currentLine- 1);
                }
            }
        }
        return response;
    }*/

    public List<BdQuestion> getAllQuestions() {
        return questionRepo.findAll();
    }

    public List<BdQuestion> getQuestionsForModule(Long moduleId) {
        return questionRepo.findQuestionsForModule(moduleId);
    }

    @Transactional
    public BdQuestion save(BdQuestion q) {
        if (q.getReponses() != null) {
            q.getReponses().forEach(r -> r.setQuestion(q));
        }
        return questionRepo.save(q);
    }

    @Transactional
    public BdQuestion update(Long id, BdQuestion q) {
        BdQuestion existing = questionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Question non trouvée"));

        existing.setTexte(q.getTexte());
        existing.setImage(q.getImage());
        existing.setNote(q.getNote());
        existing.setDifficultee(q.getDifficultee());
        existing.setType(q.getType());
        existing.setNature(q.getNature());
        existing.setModule(q.getModule());

        existing.getReponses().clear();
        if (q.getReponses() != null) {
            q.getReponses().forEach(r -> {
                r.setQuestion(existing);
                existing.getReponses().add(r);
            });
        }

        return questionRepo.save(existing);
    }

@Transactional
public BdQuestion toggleStatus(Long id) {
    BdQuestion q = questionRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Question non trouvée"));

    q.setStatut(!q.isStatut());
    return questionRepo.save(q);
}

    @Transactional
    public void activateBulk(List<Long> ids) {
        List<BdQuestion> list = questionRepo.findAllById(ids);
        list.forEach(q -> q.setStatut(true));
        questionRepo.saveAll(list);
    }

    @Transactional
    public void deactivateBulk(List<Long> ids) {
        List<BdQuestion> list = questionRepo.findAllById(ids);
        list.forEach(q -> q.setStatut(false));
        questionRepo.saveAll(list);
    }

    public void delete(Long id) {
        boolean used = questionEpreuveRepository.existsByQuestion_IdQuestion(id);

        if (used) {
            throw new RuntimeException("Cette question est liée à des épreuves et ne peut pas être supprimée.");
        }

        questionRepo.deleteById(id);
    }

    public List<String> deleteBulk(List<Long> ids) {

        List<String> messages = new ArrayList<>();

        for (Long id : ids) {

            boolean used = questionEpreuveRepository.existsByQuestion_IdQuestion(id);

            if (used) {
                messages.add("Question " + id + " liée à des épreuves");
            } else {
                questionRepo.deleteById(id);
                messages.add("Question " + id + " supprimée avec succès");
            }
        }

        return messages;
    }

}