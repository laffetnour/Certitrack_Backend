package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.ScoreGMetrixRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.example.projetcertitrack.backend.entity.Module;

@Service
@RequiredArgsConstructor
public class SessionExamenService
{

    private final SessionExamenRepository sessionRepo;
    private final EtablissementRepository etablissementRepo;
    private final ModuleRepository moduleRepo;


    public void mettreAJourEtat(SessionExamen session)
    {
        if (session.getEtat() == EtatSessionExamen.CLOTUREE) return;

        LocalDateTime maintenant = LocalDateTime.now();

        int heures = (session.getHeuresAvantFermeture() != null) ? session.getHeuresAvantFermeture() : 0;
        LocalDateTime limiteReservation = session.getDateHeureExamen().minusHours(heures);

        boolean tempsDepasse = maintenant.isAfter(limiteReservation);
        boolean estPlein = session.getNbReservations() >= session.getCapacite();

        if (tempsDepasse || estPlein)
        {
            session.setEtat(EtatSessionExamen.CLOTUREE);
        }
        else
        {
            session.setEtat(EtatSessionExamen.EN_COURS);
        }
    }

    @Transactional
    public SessionExamen updateSession(Long id, SessionExamen updatedData)
    {
        SessionExamen existing = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        if (existing.getEtat() == EtatSessionExamen.CLOTUREE)
        {
            throw new RuntimeException("Modification refusée : La session est déjà clôturée.");
        }

        if (updatedData.getModule() != null)
        {
            Module module = moduleRepo.findById(updatedData.getModule().getIdModule())
                    .orElseThrow(() -> new RuntimeException("Module introuvable"));
            if (!module.isDisponibilite())
            {
                throw new RuntimeException("Le module sélectionné n'est pas actif.");
            }
            existing.setModule(module);
        }

        existing.setNomExamen(updatedData.getNomExamen());
        existing.setDateHeureExamen(updatedData.getDateHeureExamen());
        existing.setHeuresAvantFermeture(updatedData.getHeuresAvantFermeture());
        existing.setCapacite(updatedData.getCapacite());
        existing.setCentreExamen(updatedData.getCentreExamen());
        existing.setLangue(updatedData.getLangue());
        existing.setCodeAcces(updatedData.getCodeAcces());

        mettreAJourEtat(existing);
        return sessionRepo.save(existing);
    }


    @Transactional
    public void deleteSession(Long id)
    {
        SessionExamen session = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        if (session.getReservations() != null && !session.getReservations().isEmpty())
        {
            throw new RuntimeException("Suppression impossible : des candidats ont déjà réservé pour cette session.");
        }

        sessionRepo.delete(session);
    }



    @Transactional
    public SessionExamen createSession(SessionExamen newSession, Long etabId) {
        Etablissement etab = etablissementRepo.findById(etabId)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        Module module = moduleRepo.findById(newSession.getModule().getIdModule())
                .orElseThrow(() -> new RuntimeException("Module introuvable"));

        if (!module.isDisponibilite())
        {
            throw new RuntimeException("Impossible de créer une session : le module " + module.getNom() + " n'est pas actif.");
        }

        newSession.setEtablissement(etab);
        newSession.setModule(module);

        mettreAJourEtat(newSession);
        return sessionRepo.save(newSession);
    }


    public List<SessionExamen> getSessionsByEtablissements(List<Long> ids)
    {
        List<SessionExamen> sessions = sessionRepo.findByEtablissement_IdEtabIn(ids);
        sessions.forEach(this::mettreAJourEtat);
        return sessions;
    }
}
