package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SessionStatusScheduler {

    private final SessionExamenRepository sessionRepo;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void autoUpdateStatus()
    {
        LocalDateTime maintenant = LocalDateTime.now();
        List<SessionExamen> sessions = sessionRepo.findAll().stream()
                .filter(s -> s.getEtat() != EtatSessionExamen.CLOTUREE)
                .toList();

        for (SessionExamen session : sessions)
        {
            EtatSessionExamen ancienEtat = session.getEtat();
            int heures = (session.getHeuresAvantFermeture() != null) ? session.getHeuresAvantFermeture() : 0;
            LocalDateTime limiteFermeture = session.getDateHeureExamen().minusHours(heures);
            boolean tempsDepasse = maintenant.isAfter(limiteFermeture);
            boolean estPlein = session.getNbReservations() >= session.getCapacite();

            if (tempsDepasse || estPlein)
            {
                session.setEtat(EtatSessionExamen.CLOTUREE);
                sessionRepo.save(session);
                System.out.println("[SCHEDULER] Session ID " + session.getId() + " -> CLÔTURÉE");
            }
            else {
                if (ancienEtat != EtatSessionExamen.EN_COURS) {
                    session.setEtat(EtatSessionExamen.EN_COURS);
                    sessionRepo.save(session);
                    System.out.println("[SCHEDULER] Session ID " + session.getId() + " -> EN_COURS");
                }
            }
        }
    }
}
