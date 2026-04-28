package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.InscriptionGmetrixDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SessionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor

public class InscriptionService {

    private final InscriptionRepository inscriptionRepo;
    private final SessionRepository sessionRepo;
    private final CandidatRepository candidatRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    private final EmailService emailService;

    @Transactional
    public void inscrireCandidat(String email, Long sessionId, Long moduleTenantId) {

        Candidat candidat = candidatRepo.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Erreur : Compte introuvable."));

        Session session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable."));

        ModuleTenant moduleSelectionne = moduleTenantRepo.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("Module introuvable."));

        if (!session.getModulesTenants().contains(moduleSelectionne)) {
            throw new RuntimeException("Ce module ne fait pas partie de la session sélectionnée.");
        }

        if (session.getEtat() != EtatSession.enCours) {
            throw new RuntimeException("Les inscriptions pour cette session ne sont pas ouvertes.");
        }
        if (inscriptionRepo.existsByCandidatAndSessionAndModuleTenant(candidat, session, moduleSelectionne)) {
            throw new RuntimeException("Vous êtes déjà inscrit à ce module.");
        }

        Inscription inscription = new Inscription();
        inscription.setCandidat(candidat);
        inscription.setSession(session);
        inscription.setModuleTenant(moduleSelectionne);
        inscriptionRepo.save(inscription);

        String nomModule = moduleSelectionne.getModule().getNom();

        if (moduleSelectionne.isAvecTest()) {
            emailService.sendInscriptionEmailAvecTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    session.getDateFin()
            );
        } else {
            emailService.sendInscriptionEmailSansTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    0
            );
        }
    }

    public long compterInscriptionsCandidat(Long idCandidat) {
        return inscriptionRepo.countByCandidatIdUtilisateur(idCandidat);
    }


    //afficher scores gmetrix au candidat

    public List<InscriptionGmetrixDTO> getInscriptionsAvecDecision(Long candidatId) {

        List<Inscription> inscriptions =
                inscriptionRepo.findByCandidat_IdUtilisateur(candidatId);

        return inscriptions.stream().map(insc -> {

            InscriptionGmetrixDTO dto = new InscriptionGmetrixDTO();

            dto.setInscriptionId(insc.getIdInscription());
            dto.setModuleTenantId(insc.getModuleTenant().getId());
            dto.setModule(insc.getModuleTenant().getModule().getNom());
            dto.setSession(insc.getSession().getTitre());

            Integer seuil = insc.getModuleTenant().getSeuilScore();
            dto.setSeuilScore(seuil);

            // 🔥 score GMetrix (mode testing)
            Float score = insc.getScoresGmetrix()
                    .stream()
                    .filter(s -> "testing".equalsIgnoreCase(s.getMode()))
                    .map(ScoreGMetrix::getScorePercent)
                    .max(Float::compareTo)
                    .orElse(null);

            dto.setScoreGmetrix(score);

            // 🔥 décision métier
            boolean allowed = score != null && seuil != null && score >= seuil;
            dto.setPeutReserverExamen(allowed);

            return dto;

        }).toList();
    }
}