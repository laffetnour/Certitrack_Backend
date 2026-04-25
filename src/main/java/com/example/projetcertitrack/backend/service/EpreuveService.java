package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EpreuveService {

    private final SessionRepository sessionRepository;
    private final BdQuestionRepository questionRepository;
    private final EpreuveRepository epreuveRepository;
    private final CandidatRepository candidatRepository;
    private final BdReponseRepository reponseRepository;
    private final ModuleTenantRepository moduleTenantRepository;


    @Transactional
    public Epreuve genererEpreuve(Long sessionId, Long moduleTenantId, String email) { // 🔥 Ajout de moduleTenantId

        Candidat candidat = candidatRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Candidat introuvable"));

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // 🔥 Récupération du ModuleTenant spécifique choisi pour le test
        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("Module spécifique introuvable"));

        // 🔥 Mise à jour de la vérification : On vérifie si l'épreuve existe pour ce module précis
        if (epreuveRepository.existsByCandidatAndSessionAndModuleTenant(candidat, session, mt)) {
            throw new RuntimeException("Vous avez déjà passé le test pour ce module");
        }

        // On récupère le module métier
        Module module = mt.getModule();

        List<BdQuestion> techniques = questionRepository
                .findByModule_IdModuleAndNatureAndStatutTrue(
                        module.getIdModule(),
                        NatureQuestion.technique
                );

        List<BdQuestion> comportementales =
                questionRepository.findByNatureAndStatutTrue(NatureQuestion.comportementale);

        // On utilise les quotas définis dans la session (ou mt si tu as des quotas par module)
        if (techniques.size() < session.getNbreQuestionTechnique()) {
            throw new RuntimeException("Pas assez de questions techniques pour le module : " + module.getNom());
        }
        if (comportementales.size() < 9) {
            throw new RuntimeException("Pas assez de questions comportementales (9 requises)");
        }

        Collections.shuffle(techniques);
        Collections.shuffle(comportementales);

        List<BdQuestion> selected = new ArrayList<>();
        selected.addAll(techniques.subList(0, session.getNbreQuestionTechnique()));
        selected.addAll(comportementales.subList(0, 9));

        Collections.shuffle(selected);

        Epreuve epreuve = Epreuve.builder()
                .candidat(candidat)
                .session(session)
                .moduleTenant(mt) // 🔥 On lie l'épreuve au module spécifique
                .dhEpreuve(new Date())
                //.duree(session.getDureeMax())
                //.duree(session.getDureeMax())
                .duree(session.getDureeMax())
                .score(0f)
                .questions(new ArrayList<>())
                .build();

        int i = 1;
        for (BdQuestion q : selected) {
            QuestionEpreuve qe = QuestionEpreuve.builder()
                    .epreuve(epreuve)
                    .question(q)
                    .numQuestion(i++)
                    .build();

            epreuve.getQuestions().add(qe);
        }

        return epreuveRepository.save(epreuve);
    }


    @Transactional
    public Epreuve validerEtCalculerScore(Long epreuveId, List<Long> reponseIds,@RequestParam int dureeSecondes) {
        Epreuve epreuve = epreuveRepository.findById(epreuveId)
                .orElseThrow(() -> new RuntimeException("Épreuve introuvable"));

        epreuve.setDuree(dureeSecondes );

        epreuve.getChoix().clear();

        for (Long rId : reponseIds) {
            BdReponse rep = reponseRepository.findById(rId)
                    .orElseThrow(() -> new RuntimeException("Réponse introuvable : " + rId));

            epreuve.getChoix().add(Choix.builder()
                    .epreuve(epreuve)
                    .reponse(rep)
                    .score(rep.getScore())
                    .build());
        }

        float noteTechnique = 0f;
        for (QuestionEpreuve qe : epreuve.getQuestions()) {
            BdQuestion question = qe.getQuestion();

            if (question.getNature() == NatureQuestion.technique) {
                List<Long> bonnesReponses = question.getReponses().stream()
                        .filter(r -> r.getScore() > 0)
                        .map(BdReponse::getIdReponse)
                        .sorted().toList();

                List<Long> choisies = reponseIds.stream()
                        .filter(id -> question.getReponses().stream()
                                .anyMatch(r -> r.getIdReponse().equals(id)))
                        .sorted().toList();

                if (!bonnesReponses.isEmpty() && bonnesReponses.equals(choisies)) {
                    noteTechnique += (question.getNote() != null) ? question.getNote() : 1.0f;
                }
            }
        }

        float pointsEngagement = (float) epreuve.getChoix().stream()
                .filter(c -> c.getReponse().getQuestion().getNature() == NatureQuestion.comportementale)
                .mapToDouble(Choix::getScore)
                .sum();

        float se = (pointsEngagement / 9f) * 10f;



        int impact = 0;

        if (se >= 8.0f) {
            // 8 à 10
            impact = 5;
        } else if (se >= 6.0f) {
            // 6 à <8
            impact = 3;
        } else if (se >= 4.0f) {
            // 4 à <6
            impact = 1;
        } else if (se >= 2.0f) {
            // 2 à <4
            impact = 0;
        } else {
            // < 2
            impact = -2;
        }

        //epreuve.setScore(noteTechnique + impact);
        float scoreFinal = noteTechnique + impact;
        epreuve.setScore(scoreFinal);

        // seuil = 7.5
        if (scoreFinal >= 7.5f) {
            epreuve.setStatus(StatusEpreuve.PASSED);
        } else {
            epreuve.setStatus(StatusEpreuve.FAILED);
        }


        return epreuveRepository.save(epreuve);
    }
}