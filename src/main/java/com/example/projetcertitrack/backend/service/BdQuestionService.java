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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/*@Service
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
}*/

@Service
@RequiredArgsConstructor
public class BdQuestionService {

    private final BdQuestionRepository questionRepo;
    private final ModuleRepository moduleRepo;
    private final QuestionEpreuveRepository questionEpreuveRepository;



    /*@Transactional
    public ImportResponse importQuestions(MultipartFile file, Long moduleId) throws Exception {
        ImportResponse response = new ImportResponse();
        int currentLine = 1;

        // 1. Déterminer si on est en mode "Comportemental" (ID 0 ou null) ou "Technique"
        boolean isBehavioral = (moduleId == null || moduleId == 0);

        Module currentModule = null;
        if (!isBehavioral) {
            currentModule = moduleRepo.findById(moduleId)
                    .orElseThrow(() -> new RuntimeException("Module non trouvé pour l'ID : " + moduleId));
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CsvToBean<QuestionImportDTO> csvToBean = new CsvToBeanBuilder<QuestionImportDTO>(reader)
                    .withType(QuestionImportDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withSeparator(',') // Assurez-vous que le CSV utilise bien la virgule
                    .build();

            for (QuestionImportDTO dto : csvToBean.parse()) {
                currentLine++;
                try {
                    // 2. Recherche de la question existante ou création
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

                    // 3. Mapping des champs de base
                    question.setTexte(dto.getTexte().trim());
                    question.setImage(dto.getImage());

                    // Sécurité pour la Difficulté (insensible à la casse)
                    try {
                        question.setDifficultee(Difficultee.valueOf(dto.getDifficultee().toLowerCase().trim()));
                    } catch (Exception e) {
                        question.setDifficultee(Difficultee.facile); // Valeur par défaut
                    }

                    // Sécurité pour le Type de question
                    try {
                        question.setType(typeQuestion.valueOf(dto.getType().trim()));
                    } catch (Exception e) {
                        question.setType(typeQuestion.choixUnique); // Valeur par défaut
                    }

                    // 4. Gestion de la Note
                    if (dto.getNote() != null && !dto.getNote().isEmpty()) {
                        String noteValue = dto.getNote().replace(',', '.').trim();
                        question.setNote(Float.parseFloat(noteValue));
                    } else {
                        question.setNote(0.0f);
                    }

                    // 5. Gestion des réponses (Clear & Add)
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

                    // 6. Sauvegarde finale
                    questionRepo.save(question);
                    response.setSuccessCount(response.getSuccessCount() + 1);

                } catch (Exception e) {
                    System.err.println("Erreur à la ligne " + currentLine + " : " + e.getMessage());
                    response.addIgnoredLine(currentLine);
                }
            }
        }
        return response;
    }*/


    @Transactional
    public ImportResponse importQuestions(MultipartFile file, Long moduleId) throws Exception {
        ImportResponse response = new ImportResponse();
        int currentLine = 1; // La ligne 1 est l'en-tête (header)

        // 1. Déterminer le mode (Comportemental si ID est null ou 0)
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
                currentLine++; // On passe à la ligne de données suivante
                try {
                    // --- 2. Recherche / Création de la question ---
                    BdQuestion question;
                    if (isBehavioral) {
                        // Pour le comportemental, on cherche par texte et nature
                        question = questionRepo.findByTexteAndNature(dto.getTexte().trim(), NatureQuestion.comportementale)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.comportementale);
                        question.setModule(null);
                    } else {
                        // Pour le technique, on cherche par texte et module
                        question = questionRepo.findByTexteAndModule(dto.getTexte().trim(), currentModule)
                                .orElse(new BdQuestion());
                        question.setNature(NatureQuestion.technique);
                        question.setModule(currentModule);
                    }

                    // --- 3. Mapping des champs (SANS try-catch interne pour voir les erreurs) ---
                    question.setTexte(dto.getTexte().trim());
                    question.setImage(dto.getImage());

                    // Si l'Enum est invalide, l'exception sera levée et capturée par le catch principal
                    question.setDifficultee(Difficultee.valueOf(dto.getDifficultee().toLowerCase().trim()));
                    question.setType(typeQuestion.valueOf(dto.getType().trim()));

                    // --- 4. Gestion de la Note ---
                    if (dto.getNote() != null && !dto.getNote().isEmpty()) {
                        String noteValue = dto.getNote().replace(',', '.').trim();
                        question.setNote(Float.parseFloat(noteValue));
                    } else {
                        question.setNote(0.0f);
                    }

                    // --- 5. Gestion des Réponses (Nettoyage et Ajout) ---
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

                    // --- 6. Sauvegarde ---
                    questionRepo.save(question);
                    response.setSuccessCount(response.getSuccessCount() + 1);

                } catch (Exception e) {
                    // --- 7. Capture de l'erreur pour l'alerte Frontend ---
                    System.err.println("Erreur à la ligne " + currentLine + " : " + e.getMessage());
                    // On ajoute le numéro de ligne pour l'alerte utilisateur
                    response.addIgnoredLine(currentLine- 1);
                    // Optionnel : e.printStackTrace(); pour débugger dans la console
                }
            }
        }
        return response;
    }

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

    /*public void delete(Long id) {
        questionRepo.deleteById(id);
    }*/

    /*public void deleteBulk(List<Long> ids) {
        questionRepo.deleteAllById(ids);
    }*/

//ajouter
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