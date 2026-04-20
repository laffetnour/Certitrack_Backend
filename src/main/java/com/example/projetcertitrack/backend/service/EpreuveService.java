package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EpreuveService {

    private final SessionRepository sessionRepository;
    private final BdQuestionRepository questionRepository;
    private final EpreuveRepository epreuveRepository;
    private final CandidatRepository candidatRepository;

    /*@Transactional
    public Epreuve genererEpreuve(Long sessionId, String email) {

        // 1. candidat
        Candidat candidat = candidatRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Candidat introuvable"));

        // 2. session
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // 3. éviter double test
        if (epreuveRepository.existsByCandidatAndSession(candidat, session)) {
            throw new RuntimeException("Vous avez déjà passé ce test");
        }

        Module module = session.getModuleTenant().getModule();

        // 4. QUESTIONS TECHNIQUES (par module)
        List<BdQuestion> techniques =
                questionRepository.findByModule_IdModuleAndNature(
                        module.getIdModule(),
                        NatureQuestion.technique
                );

        // 5. QUESTIONS COMPORTEMENTALES (GLOBAL)
        List<BdQuestion> comportementales =
                questionRepository.findByNature(NatureQuestion.comportementale);

        // DEBUG utile
        System.out.println("Techniques: " + techniques.size());
        System.out.println("Comportementales: " + comportementales.size());

        // 6. sécurité
        if (techniques.size() < session.getNbreQuestionTechnique()) {
            throw new RuntimeException("Pas assez de questions techniques");
        }

        if (comportementales.size() < 9) {
            throw new RuntimeException(
                    "Pas assez de questions comportementales. Trouvé: " + comportementales.size()
            );
        }

        // 7. shuffle
        Collections.shuffle(techniques);
        Collections.shuffle(comportementales);

        List<BdQuestion> selected = new ArrayList<>();

        selected.addAll(
                techniques.subList(0, session.getNbreQuestionTechnique())
        );

        selected.addAll(
                comportementales.subList(0, 9)
        );

        Collections.shuffle(selected);

        // 8. création épreuve
        Epreuve epreuve = Epreuve.builder()
                .candidat(candidat)
                .session(session)
                .dhEpreuve(new Date())
                .duree(session.getDureeMax())
                .score(0f)
                .build();

        // 9. questions épreuve
        List<QuestionEpreuve> qeList = new ArrayList<>();

        int i = 1;
        for (BdQuestion q : selected) {
            QuestionEpreuve qe = QuestionEpreuve.builder()
                    .epreuve(epreuve)
                    .question(q)
                    .numQuestion(i++)
                    .build();

            qeList.add(qe);
        }

        epreuve.setQuestions(qeList);

        return epreuveRepository.save(epreuve);
    }*/

    @Transactional
    public Epreuve genererEpreuve(Long sessionId, String email) {

        // 1. Récupérer le candidat
        Candidat candidat = candidatRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Candidat introuvable"));

        // 2. Récupérer la session
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // 3. Éviter le double test
        if (epreuveRepository.existsByCandidatAndSession(candidat, session)) {
            throw new RuntimeException("Vous avez déjà passé ce test");
        }

        Module module = session.getModuleTenant().getModule();

        // 4. Récupérer les questions techniques (liées au module)
        List<BdQuestion> techniques = questionRepository.findByModule_IdModuleAndNature(
                module.getIdModule(),
                NatureQuestion.technique
        );

        // 5. Récupérer les questions comportementales (globales)
        List<BdQuestion> comportementales = questionRepository.findByNature(NatureQuestion.comportementale);

        // 6. Vérification des quotas
        if (techniques.size() < session.getNbreQuestionTechnique()) {
            throw new RuntimeException("Pas assez de questions techniques en base");
        }
        if (comportementales.size() < 9) {
            throw new RuntimeException("Pas assez de questions comportementales (9 requises)");
        }

        // 7. Sélection aléatoire
        Collections.shuffle(techniques);
        Collections.shuffle(comportementales);

        List<BdQuestion> selected = new ArrayList<>();
        selected.addAll(techniques.subList(0, session.getNbreQuestionTechnique()));
        selected.addAll(comportementales.subList(0, 9));

        Collections.shuffle(selected); // Mélanger techniques et comportementales ensemble

        // 8. Création de l'épreuve (Liaison bidirectionnelle)
        Epreuve epreuve = Epreuve.builder()
                .candidat(candidat)
                .session(session)
                .dhEpreuve(new Date())
                .duree(session.getDureeMax())
                .score(0f)
                .questions(new ArrayList<>()) // Initialisation de la liste
                .build();

        // 9. Création des liens QuestionEpreuve
        int i = 1;
        for (BdQuestion q : selected) {
            QuestionEpreuve qe = QuestionEpreuve.builder()
                    .epreuve(epreuve)
                    .question(q)
                    .numQuestion(i++)
                    .build();

            // Ajout à la liste de l'épreuve pour que JPA puisse les sauvegarder via CascadeType.ALL
            epreuve.getQuestions().add(qe);
        }

        return epreuveRepository.save(epreuve);
    }
}