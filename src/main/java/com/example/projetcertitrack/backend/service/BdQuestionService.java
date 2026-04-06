package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ImportResponse;
import com.example.projetcertitrack.backend.dto.QuestionImportDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.BdQuestionRepository;
import com.example.projetcertitrack.backend.repository.CategorieQuestionRepository;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BdQuestionService {

    private final BdQuestionRepository questionRepo;
    private final CategorieQuestionRepository catRepo;

    @Transactional
    public ImportResponse importQuestions(MultipartFile file) throws Exception {
        ImportResponse response = new ImportResponse();
        int currentLine = 1;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CsvToBean<QuestionImportDTO> csvToBean = new CsvToBeanBuilder<QuestionImportDTO>(reader)
                    .withType(QuestionImportDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            for (QuestionImportDTO dto : csvToBean.parse()) {
                currentLine++;
                try {

                    CategorieQuestion cat = catRepo.findByNom(dto.getCategorie().trim())
                            .orElseGet(() -> catRepo.save(new CategorieQuestion(dto.getCategorie().trim())));


                    BdQuestion question = questionRepo.findByTexteAndCategorieQuestion(dto.getTexte().trim(), cat)
                            .orElse(new BdQuestion());

                    question.setTexte(dto.getTexte().trim());
                    question.setImage(dto.getImage());
                    question.setDifficultee(Difficultee.valueOf(dto.getDifficultee().toLowerCase()));
                    question.setType(typeQuestion.valueOf(dto.getType()));
                    question.setNature(NatureQuestion.valueOf(dto.getNature().toLowerCase()));
                    question.setCategorieQuestion(cat);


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
                    response.addIgnoredLine(currentLine);
                }
            }
        }
        return response;
    }

    public List<BdQuestion> getAllQuestions() {
        return questionRepo.findAllOptimized();
    }



    @Transactional
    public BdQuestion save(BdQuestion q) {
        // 1. Gérer la catégorie (déjà correct normalement)
        if (q.getCategorieQuestion() != null && q.getCategorieQuestion().getId() != null) {
            CategorieQuestion cat = catRepo.findById(q.getCategorieQuestion().getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
            q.setCategorieQuestion(cat);
        }

        if (q.getReponses() != null && !q.getReponses().isEmpty()) {
            for (BdReponse reponse : q.getReponses()) {

                reponse.setQuestion(q);
            }
        }

        return questionRepo.save(q);
    }

    public BdQuestion update(Long id, BdQuestion q) {
        BdQuestion existing = questionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Question non trouvée"));

        existing.setTexte(q.getTexte());
        existing.setImage(q.getImage());
        existing.setDifficultee(q.getDifficultee());
        existing.setType(q.getType());
        existing.setNature(q.getNature());
        existing.setCategorieQuestion(q.getCategorieQuestion());

        existing.getReponses().clear();
        if (q.getReponses() != null) {
            q.getReponses().forEach(r -> {
                r.setQuestion(existing);
                existing.getReponses().add(r);
            });
        }

        return questionRepo.save(existing);
    }

    public void delete(Long id) {
        questionRepo.deleteById(id);
    }

    public void toggleStatus(Long id) {
        BdQuestion q = questionRepo.findById(id).orElseThrow();
        q.setDesactivee(!q.isDesactivee());
        questionRepo.save(q);
    }

    public void activateBulk(List<Long> ids) {
        List<BdQuestion> list = questionRepo.findAllById(ids);
        list.forEach(q -> q.setDesactivee(false));
        questionRepo.saveAll(list);
    }

    public void deactivateBulk(List<Long> ids) {
        List<BdQuestion> list = questionRepo.findAllById(ids);
        list.forEach(q -> q.setDesactivee(true));
        questionRepo.saveAll(list);
    }

    public void deleteBulk(List<Long> ids) {
        questionRepo.deleteAllById(ids);
    }
}