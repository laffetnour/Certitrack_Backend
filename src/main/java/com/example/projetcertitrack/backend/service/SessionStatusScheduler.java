package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/*@Component
public class SessionStatusScheduler {

    @Autowired
    private SessionExamenRepository sessionRepo;


    @Scheduled(fixedRate = 60000)
    @Transactional
    public void autoUpdateStatus() {
        LocalDateTime maintenant = LocalDateTime.now();

        // On récupère uniquement les sessions qui ne sont pas encore clôturées
        List<SessionExamen> sessions = sessionRepo.findAll().stream()
                .filter(s -> s.getEtat() != EtatSessionExamen.CLOTUREE)
                .collect(Collectors.toList());

        for (SessionExamen session : sessions) {
            EtatSessionExamen ancienEtat = session.getEtat();
            EtatSessionExamen nouvelEtat = ancienEtat;

            // Logique de transition temporelle
            if (maintenant.isBefore(session.getDateDebutReservation())) {
                nouvelEtat = EtatSessionExamen.PLANIFIEE;
            }
            else if (maintenant.isAfter(session.getDateDebutReservation()) &&
                    maintenant.isBefore(session.getDateFinReservation())) {
                nouvelEtat = EtatSessionExamen.EN_COURS;
            }
            else if (maintenant.isAfter(session.getDateFinReservation())) {
                nouvelEtat = EtatSessionExamen.CLOTUREE;
            }

            // On n'enregistre en BDD QUE si l'état a réellement changé
            if (ancienEtat != nouvelEtat) {
                session.setEtat(nouvelEtat);
                sessionRepo.save(session);
                System.out.println("[SCHEDULER] Session ID " + session.getId() +
                        " mise à jour : " + ancienEtat + " -> " + nouvelEtat);
            }
        }
    }
}*/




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

    @Scheduled(fixedRate = 60000) // S'exécute toutes les minutes
    @Transactional
    public void autoUpdateStatus() {
        LocalDateTime maintenant = LocalDateTime.now();

        // Récupérer les sessions non clôturées
        List<SessionExamen> sessions = sessionRepo.findAll().stream()
                .filter(s -> s.getEtat() != EtatSessionExamen.CLOTUREE)
                .toList();

        for (SessionExamen session : sessions) {
            EtatSessionExamen ancienEtat = session.getEtat();

            // 1. Calcul de la limite de fermeture
            int heures = (session.getHeuresAvantFermeture() != null) ? session.getHeuresAvantFermeture() : 0;
            LocalDateTime limiteFermeture = session.getDateHeureExamen().minusHours(heures);

            // 2. Vérification des conditions de clôture
            boolean tempsDepasse = maintenant.isAfter(limiteFermeture);
            boolean estPlein = session.getNbReservations() >= session.getCapacite();

            if (tempsDepasse || estPlein) {
                // On passe à CLOTUREE
                session.setEtat(EtatSessionExamen.CLOTUREE);
                sessionRepo.save(session);
                System.out.println("[SCHEDULER] Session ID " + session.getId() + " -> CLÔTURÉE");
            }
            else {
                // Par défaut, si elle n'est pas clôturée et n'était pas déjà EN_COURS
                if (ancienEtat != EtatSessionExamen.EN_COURS) {
                    session.setEtat(EtatSessionExamen.EN_COURS);
                    sessionRepo.save(session);
                    System.out.println("[SCHEDULER] Session ID " + session.getId() + " -> EN_COURS");
                }
            }
        }
    }
}
