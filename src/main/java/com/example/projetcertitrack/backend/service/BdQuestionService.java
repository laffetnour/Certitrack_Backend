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
                    // 1. GESTION CATEGORIE (Création si inexistante)
                    CategorieQuestion cat = catRepo.findByNom(dto.getCategorie().trim())
                            .orElseGet(() -> catRepo.save(new CategorieQuestion(dto.getCategorie().trim())));

                    // 2. UPSERT (Recherche par texte + catégorie)
                    BdQuestion question = questionRepo.findByTexteAndCategorieQuestion(dto.getTexte().trim(), cat)
                            .orElse(new BdQuestion());

                    question.setTexte(dto.getTexte().trim());
                    question.setImage(dto.getImage());
                    question.setDifficultee(Difficultee.valueOf(dto.getDifficultee().toLowerCase()));
                    question.setType(typeQuestion.valueOf(dto.getType()));
                    question.setCategorieQuestion(cat);

                    // 3. RÉINITIALISATION DES RÉPONSES POUR L'UPDATE
                    if (question.getReponses() != null) {
                        question.getReponses().clear();
                    } else {
                        question.setReponses(new ArrayList<>());
                    }

                    // 4. PARSING DES RÉPONSES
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
}