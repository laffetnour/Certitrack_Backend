package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.InscriptionGmetrixDTO;
import com.example.projetcertitrack.backend.dto.ModuleStatDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;

import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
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

            dto.setInscriptionId(insc.getIdInscription());
            dto.setModuleTenantId(insc.getModuleTenant().getId());
            dto.setModule(insc.getModuleTenant().getModule().getNom());
            dto.setSession(insc.getSession().getTitre());

            Integer seuil = insc.getModuleTenant().getSeuilScore();
            dto.setSeuilScore(seuil);

            /*Float score = insc.getScoresGmetrix()
                    .stream()
                    .filter(s -> "testing".equalsIgnoreCase(s.getMode()))
                    .map(ScoreGMetrix::getScorePercent)
                    .max(Float::compareTo)
                    .orElse(null);

            dto.setScoreGmetrix(score);*/
            Float score = insc.getScoresGmetrix().stream()
                    .filter(s -> "testing".equalsIgnoreCase(s.getMode()))
                    .map(ScoreGMetrix::getScorePercent)
                    .max(Float::compareTo)
                    .orElse(null);
            dto.setScoreGmetrix(score);


            /*SessionExamen sessionExamen = sessionExamenRepository.findAll().stream()
                    .filter(s -> s.getModule() != null &&
                            s.getModule().getIdModule().equals(insc.getModuleTenant().getModule().getIdModule()))
                    .filter(s -> s.getEtat() == EtatSessionExamen.EN_COURS)
                    .findFirst()
                    .orElse(null);

            boolean memeEtab = false;
            if (sessionExamen != null && sessionExamen.getEtablissement() != null) {
                Candidat cand = (Candidat) insc.getCandidat();



                if (cand.getEtablissement() != null) {

                    Long idEtabCandidat = cand.getEtablissement().getIdEtab();
                    Long idEtabSession = sessionExamen.getEtablissement().getIdEtab();

                    memeEtab = idEtabCandidat.equals(idEtabSession);
                }
            }*/

            // --- 3. Recherche optimisée de la session (Correction B) ---
            Utilisateur user = insc.getCandidat();
            Candidat cand = (Candidat) Hibernate.unproxy(user);
            //Candidat cand = (Candidat) insc.getCandidat();
            SessionExamen sessionExamen = null;
            boolean memeEtab = false;

            // Vérification de l'établissement du candidat (Correction Sécurité)
            if (cand.getEtablissement() != null) {
                Long idEtabCand = cand.getEtablissement().getIdEtab();
                Long idMod = insc.getModuleTenant().getModule().getIdModule();

                // Appel de la requête SQL optimisée
                //sessionExamen = sessionExamenRepository.findAvailableSession(idMod, idEtabCand).orElse(null);
                var sessions = sessionExamenRepository.findAvailableSessions(idMod, idEtabCand);
                sessionExamen = sessions.isEmpty() ? null : sessions.get(0);

                if (sessionExamen != null) {
                    memeEtab = true; // Forcément vrai grâce au filtre SQL
                }
            }

            dto.setMemeEtablissement(memeEtab);
            dto.setSessionDisponible(sessionExamen != null);
            dto.setSessionOuverte(sessionExamen != null && sessionExamen.getEtat() == EtatSessionExamen.EN_COURS);
            Long idModuleConcret = insc.getModuleTenant().getModule().getIdModule();

// On vérifie si parmis toutes ses inscriptions au même module, une possède une réservation
            boolean dejaReserveSurCeModule = inscriptions.stream()
                    .filter(i -> i.getModuleTenant().getModule().getIdModule().equals(idModuleConcret))
                    .anyMatch(i -> i.getReservationExamen() != null);

// 2. Si c'est réservé, on cherche la date de la réservation existante
            if (dejaReserveSurCeModule) {
                dto.setDejaReserve(true);

                // On récupère la date de la réservation (celle qui n'est pas nulle)
                inscriptions.stream()
                        .filter(i -> i.getModuleTenant().getModule().getIdModule().equals(idModuleConcret))
                        .filter(i -> i.getReservationExamen() != null)
                        .findFirst()
                        .ifPresent(i -> dto.setDateReservation(i.getReservationExamen().getDateReservation()));
            } else {
                dto.setDejaReserve(false);
            }
            //dto.setDejaReserve(insc.getReservationExamen() != null);

            dto.setSessionExamenId(sessionExamen != null ? sessionExamen.getId() : null);
            dto.setEtatSessionExamen(sessionExamen != null ? sessionExamen.getEtat().name() : null);

            if (insc.getReservationExamen() != null) {
                dto.setDateReservation(insc.getReservationExamen().getDateReservation());
            }

            boolean eligible = score != null && seuil != null && score >= seuil;
            dto.setEligibleGmetrix(eligible);

            boolean peutReserver = eligible
                    && memeEtab
                    && dto.isSessionOuverte()
                    //&& !dto.isDejaReserve();
                    && !dejaReserveSurCeModule;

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