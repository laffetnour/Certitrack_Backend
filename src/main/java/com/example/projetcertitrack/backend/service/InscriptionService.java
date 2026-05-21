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

public class InscriptionService
{

    private final InscriptionRepository inscriptionRepo;
    private final SessionRepository sessionRepo;
    private final CandidatRepository candidatRepo;
    private final ModuleTenantRepository moduleTenantRepo;
    private final EmailService emailService;
    private final SessionExamenRepository sessionExamenRepository;

    @Transactional
    public void inscrireCandidat(String email, Long sessionId, Long moduleTenantId)
    {

        Candidat candidat = candidatRepo.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Erreur : Compte introuvable."));

        Session session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable."));

        ModuleTenant moduleSelectionne = moduleTenantRepo.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("Module introuvable."));

        if (!session.getModulesTenants().contains(moduleSelectionne))
        {
            throw new RuntimeException("Ce module ne fait pas partie de la session sélectionnée.");
        }

        if (session.getEtat() != EtatSession.enCours)
        {
            throw new RuntimeException("Les inscriptions pour cette session ne sont pas ouvertes.");
        }
        if (inscriptionRepo.existsByCandidatAndSessionAndModuleTenant(candidat, session, moduleSelectionne))
        {
            throw new RuntimeException("Vous êtes déjà inscrit à ce module.");
        }

        Inscription inscription = new Inscription();
        inscription.setCandidat(candidat);
        inscription.setSession(session);
        inscription.setModuleTenant(moduleSelectionne);
        inscriptionRepo.save(inscription);

        String nomModule = moduleSelectionne.getModule().getNom();

        if (moduleSelectionne.isAvecTest())
        {
            emailService.sendInscriptionEmailAvecTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    session.getDateFin()
            );
        }
        else
        {
            emailService.sendInscriptionEmailSansTest(
                    candidat.getEmailProfessionnel(),
                    candidat.getPrenom(),
                    nomModule,
                    0
            );
        }
    }

    public long compterInscriptionsCandidat(Long idCandidat)
    {
        return inscriptionRepo.countByCandidatIdUtilisateur(idCandidat);
    }

    public List<InscriptionGmetrixDTO> getInscriptionsAvecDecision(Long candidatId)
    {

        List<Inscription> inscriptions =
                inscriptionRepo.findByCandidat_IdUtilisateur(candidatId);

        return inscriptions.stream().map(insc ->
        {

            InscriptionGmetrixDTO dto = new InscriptionGmetrixDTO();

            dto.setInscriptionId(insc.getIdInscription());
            dto.setModuleTenantId(insc.getModuleTenant().getId());
            dto.setModule(insc.getModuleTenant().getModule().getNom());
            dto.setSession(insc.getSession().getTitre());

            Integer seuil = insc.getModuleTenant().getSeuilScore();
            dto.setSeuilScore(seuil);

            Float score = insc.getScoresGmetrix().stream()
                    .filter(s -> "testing".equalsIgnoreCase(s.getMode()))
                    .map(ScoreGMetrix::getScorePercent)
                    .max(Float::compareTo)
                    .orElse(null);
            dto.setScoreGmetrix(score);
            Utilisateur user = insc.getCandidat();
            Candidat cand = (Candidat) Hibernate.unproxy(user);
            SessionExamen sessionExamen = null;
            boolean memeEtab = false;

            if (cand.getEtablissement() != null)
            {
                Long idEtabCand = cand.getEtablissement().getIdEtab();
                Long idMod = insc.getModuleTenant().getModule().getIdModule();
                var sessions = sessionExamenRepository.findAvailableSessions(idMod, idEtabCand);
                sessionExamen = sessions.isEmpty() ? null : sessions.get(0);

                if (sessionExamen != null)
                {
                    memeEtab = true;
                }
            }

            dto.setMemeEtablissement(memeEtab);
            dto.setSessionDisponible(sessionExamen != null);
            dto.setSessionOuverte(sessionExamen != null && sessionExamen.getEtat() == EtatSessionExamen.EN_COURS);
            Long idModuleConcret = insc.getModuleTenant().getModule().getIdModule();

            boolean dejaReserveSurCeModule = inscriptions.stream()
                    .filter(i -> i.getModuleTenant().getModule().getIdModule().equals(idModuleConcret))
                    .anyMatch(i -> i.getReservationExamen() != null);

            if (dejaReserveSurCeModule)
            {
                dto.setDejaReserve(true);
                inscriptions.stream()
                        .filter(i -> i.getModuleTenant().getModule().getIdModule().equals(idModuleConcret))
                        .filter(i -> i.getReservationExamen() != null)
                        .findFirst()
                        .ifPresent(i -> dto.setDateReservation(i.getReservationExamen().getDateReservation()));
            }
            else
            {
                dto.setDejaReserve(false);
            }

            dto.setSessionExamenId(sessionExamen != null ? sessionExamen.getId() : null);
            dto.setEtatSessionExamen(sessionExamen != null ? sessionExamen.getEtat().name() : null);

            if (insc.getReservationExamen() != null)
            {
                dto.setDateReservation(insc.getReservationExamen().getDateReservation());
            }

            boolean eligible = score != null && seuil != null && score >= seuil;
            dto.setEligibleGmetrix(eligible);

            boolean peutReserver = eligible
                    && memeEtab
                    && dto.isSessionOuverte()
                    && !dejaReserveSurCeModule;

            dto.setPeutReserverExamen(peutReserver);

            return dto;

        }).toList();
    }


    public Map<String, Integer> getStatsCirculaire(Long candidatId)
    {

        List<InscriptionGmetrixDTO> data = getInscriptionsAvecDecision(candidatId);
        int eligibleReserve = 0;
        int eligibleNonReserve = 0;
        int nonEligible = 0;

        for (InscriptionGmetrixDTO dto : data)
        {
            boolean eligible = dto.isEligibleGmetrix();
            boolean reserve = dto.isDejaReserve();

            if (eligible && reserve)
            {
                eligibleReserve++;
            }

            else if (eligible && !reserve)
            {
                eligibleNonReserve++;
            }

            else
            {
                nonEligible++;
            }
        }

        Map<String, Integer> stats = new HashMap<>();
        stats.put("eligibleReserve", eligibleReserve);
        stats.put("eligibleNonReserve", eligibleNonReserve);
        stats.put("nonEligible", nonEligible);


        return stats;
    }


    public List<ModuleStatDTO> get5LeastUsedModules(Long tenantId)
    {
        return inscriptionRepo.findLeastUsedModulesByTenant(
                tenantId,
                PageRequest.of(0, 5)
        );
    }
}