package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.InscriptionGmetrixDTO;
import com.example.projetcertitrack.backend.dto.ModuleStatDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;



@Service
@RequiredArgsConstructor

public class InscriptionService {

    private final InscriptionRepository inscriptionRepo;
    private final SessionRepository sessionRepo;
    private final CandidatRepository candidatRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    private final EmailService emailService;
    private final SessionExamenRepository sessionExamenRepository;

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

    /*public List<InscriptionGmetrixDTO> getInscriptionsAvecDecision(Long candidatId) {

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







            boolean eligibleGmetrix = score != null && seuil != null && score >= seuil;

            SessionExamen sessionExamen =
                    sessionExamenRepository.findAll().stream()
                            .filter(s -> s.getEtat() == EtatSessionExamen.EN_COURS)
                            .filter(s -> s.getModulesAutorises().contains(insc.getModuleTenant()))
                            .findFirst()
                            .orElse(null);

            boolean sessionDisponible = sessionExamen != null;

            boolean sessionOuverte =
                    sessionExamen != null &&
                            sessionExamen.getEtat() == EtatSessionExamen.EN_COURS;

            boolean dejaReserve = insc.getReservationExamen() != null;

            // 👉 mapping DTO
            // 👉 mapping DTO
            dto.setSessionDisponible(sessionDisponible);
            dto.setSessionOuverte(sessionOuverte);
            dto.setDejaReserve(dejaReserve);

            dto.setSessionExamenId(
                    sessionExamen != null ? sessionExamen.getId() : null
            );

            dto.setEtatSessionExamen(
                    sessionExamen != null ? sessionExamen.getEtat().name() : null
            );

            if (dejaReserve) {
                dto.setDateReservation(insc.getReservationExamen().getDateReservation());
            }

           // ✅ NOUVELLE LOGIQUE PROPRE

            boolean eligible = score != null && seuil != null && score >= seuil;
            dto.setEligibleGmetrix(eligible);

            boolean peutReserver = eligible
                    && sessionExamen != null
                    && sessionExamen.getEtat() == EtatSessionExamen.EN_COURS
                    && !dejaReserve;

            dto.setPeutReserverExamen(peutReserver);








            return dto;

        }).toList();
    }*/


    public List<InscriptionGmetrixDTO> getInscriptionsAvecDecision(Long candidatId) {

        List<Inscription> inscriptions =
                inscriptionRepo.findByCandidat_IdUtilisateur(candidatId);

        return inscriptions.stream().map(insc -> {

            InscriptionGmetrixDTO dto = new InscriptionGmetrixDTO();

            // 1. Informations de base (Module, Session GMetrix, Seuil)
            dto.setInscriptionId(insc.getIdInscription());
            dto.setModuleTenantId(insc.getModuleTenant().getId());
            dto.setModule(insc.getModuleTenant().getModule().getNom());
            dto.setSession(insc.getSession().getTitre());

            Integer seuil = insc.getModuleTenant().getSeuilScore();
            dto.setSeuilScore(seuil);

            // 2. Score GMetrix (mode testing)
            Float score = insc.getScoresGmetrix()
                    .stream()
                    .filter(s -> "testing".equalsIgnoreCase(s.getMode()))
                    .map(ScoreGMetrix::getScorePercent)
                    .max(Float::compareTo)
                    .orElse(null);

            dto.setScoreGmetrix(score);


            /*SessionExamen sessionExamen =
                    sessionExamenRepository.findAll().stream()
                            .filter(s -> s.getEtat() == EtatSessionExamen.EN_COURS)
                            .filter(s -> s.getModuleAutorise() != null &&
                                    s.getModuleAutorise().getId().equals(insc.getModuleTenant().getId()))
                            .findFirst()
                            .orElse(null);*/

            SessionExamen sessionExamen = sessionExamenRepository.findAll().stream()
                    .filter(s -> s.getModule() != null &&
                            s.getModule().getIdModule().equals(insc.getModuleTenant().getModule().getIdModule()))
                    .filter(s -> s.getEtat() == EtatSessionExamen.EN_COURS)
                    .findFirst()
                    .orElse(null);

            // 4. 🛡️ LOGIQUE ÉTABLISSEMENT
            boolean memeEtab = false;
            if (sessionExamen != null && sessionExamen.getEtablissement() != null) {
                // On récupère l'objet Candidat lié à l'inscription
                Candidat cand = (Candidat) insc.getCandidat();

                // On vérifie si le candidat a un établissement et si c'est le même que la session
                if (cand.getEtablissements() != null && !cand.getEtablissements().isEmpty()) {
                    Long idEtabCandidat = cand.getEtablissements().get(0).getIdEtab();
                    Long idEtabSession = sessionExamen.getEtablissement().getIdEtab();

                    memeEtab = idEtabCandidat.equals(idEtabSession);
                }
            }

            // 5. Mapping des états pour le DTO (Backend -> Frontend)
            dto.setMemeEtablissement(memeEtab);
            dto.setSessionDisponible(sessionExamen != null);
            dto.setSessionOuverte(sessionExamen != null && sessionExamen.getEtat() == EtatSessionExamen.EN_COURS);
            dto.setDejaReserve(insc.getReservationExamen() != null);

            dto.setSessionExamenId(sessionExamen != null ? sessionExamen.getId() : null);
            dto.setEtatSessionExamen(sessionExamen != null ? sessionExamen.getEtat().name() : null);

            if (insc.getReservationExamen() != null) {
                dto.setDateReservation(insc.getReservationExamen().getDateReservation());
            }

            // 6. ✅ LOGIQUE DE DÉCISION FINALE
            boolean eligible = score != null && seuil != null && score >= seuil;
            dto.setEligibleGmetrix(eligible);

            // La réservation n'est possible que si : Score OK + Session Ouverte + Même Établissement + Pas de doublon
            boolean peutReserver = eligible
                    && memeEtab
                    && dto.isSessionOuverte()
                    && !dto.isDejaReserve();

            dto.setPeutReserverExamen(peutReserver);

            return dto;

        }).toList();
    }



    //statistique gmetrix et reservation

    public Map<String, Integer> getStatsCirculaire(Long candidatId) {

        List<InscriptionGmetrixDTO> data = getInscriptionsAvecDecision(candidatId);

        int eligibleReserve = 0;
        int eligibleNonReserve = 0;
        int nonEligible = 0;



        for (InscriptionGmetrixDTO dto : data) {

            boolean eligible = dto.isEligibleGmetrix();
            boolean reserve = dto.isDejaReserve();

            // 🟢 ÉLIGIBLE + RÉSERVÉ
            if (eligible && reserve) {
                eligibleReserve++;
            }

            // 🟡 ÉLIGIBLE + NON RÉSERVÉ
            else if (eligible && !reserve) {
                eligibleNonReserve++;
            }

            // 🔴 NON ÉLIGIBLE
            else {
                nonEligible++;
            }
        }

        Map<String, Integer> stats = new HashMap<>();
        stats.put("eligibleReserve", eligibleReserve);
        stats.put("eligibleNonReserve", eligibleNonReserve);
        stats.put("nonEligible", nonEligible);


        return stats;
    }


    public List<ModuleStatDTO> get5LeastUsedModules(Long tenantId) {
        return inscriptionRepo.findLeastUsedModulesByTenant(
                tenantId,
                PageRequest.of(0, 5)
        );
    }
}