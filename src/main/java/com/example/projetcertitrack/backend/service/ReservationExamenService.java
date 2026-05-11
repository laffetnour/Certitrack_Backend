package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import com.example.projetcertitrack.backend.repository.ReservationExamenRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReservationExamenService {

    private final ReservationExamenRepository reservationRepo;
    private final InscriptionRepository inscriptionRepo;
    private final SessionExamenRepository sessionRepo;
    private final EmailService emailService;
    private final SessionExamenService sessionExamenService;

    @Transactional
    public void reserver(Long inscriptionId, Long sessionExamenId, String usernameCertiport) {

        Inscription inscription = inscriptionRepo.findById(inscriptionId)
                .orElseThrow(() -> new RuntimeException("Inscription introuvable"));

        if (inscription.getReservationExamen() != null) {
            throw new RuntimeException("Cette inscription a déjà une réservation.");
        }
        SessionExamen session = sessionRepo.findById(sessionExamenId)
                .orElseThrow(() -> new RuntimeException("Session examen introuvable"));

        // 2. Mettre à jour l'état (via le service SessionExamenService)
        // Note: Si la méthode mettreAJourEtat est private dans SessionExamenService,
        // passez-la en public ou créez une méthode public refreshSessionEtat(SessionExamen s)
        sessionExamenService.mettreAJourEtat(session);

        if (session.getEtat() == EtatSessionExamen.CLOTUREE) {
            throw new RuntimeException("La session est complète ou le délai de réservation est dépassé.");
        }




        // B. Vérifier l'établissement (Important !)

        if (usernameCertiport == null || usernameCertiport.trim().isEmpty()) {
            throw new RuntimeException("Email obligatoire");
        }

        if (!usernameCertiport.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new RuntimeException("Format email invalide");
        }


       /* Inscription inscription = inscriptionRepo.findById(inscriptionId)
                .orElseThrow(() -> new RuntimeException("Inscription introuvable"));

        // 🔥 BLOQUER DOUBLE RÉSERVATION
        if (inscription.getReservationExamen() != null) {
            throw new RuntimeException("Cette inscription a déjà une réservation !");
        }*/

        /*SessionExamen session = sessionRepo.findById(sessionExamenId)
                .orElseThrow(() -> new RuntimeException("Session examen introuvable"));*/

        // 🔥 vérifier session ouverte
        if (session.getEtat() != EtatSessionExamen.EN_COURS) {
            throw new RuntimeException("Les réservations ne sont pas encore ouvertes");
        }

        ReservationExamen reservation = new ReservationExamen();

        reservation.setInscription(inscription);
        reservation.setSessionExamen(session);
        reservation.setUsernameCertiport(usernameCertiport);
        //reservation.setCandidat((Candidat) inscription.getCandidat());
        Utilisateur u = inscription.getCandidat();
        u = (Utilisateur) Hibernate.unproxy(u);
        if (!(u instanceof Candidat candidat)) {
            throw new RuntimeException(
                    "L'utilisateur lié à l'inscription n'est pas un candidat. Type réel = "
                            + u.getClass().getName()
            );
        }


        reservation.setCandidat(candidat);

        reservationRepo.save(reservation);

        // 🔥 lier côté inscription (important pour cohérence)
        inscription.setReservationExamen(reservation);

        // 🔥 EMAIL
       /* emailService.sendReservationEmail(
                candidat.getEmailProfessionnel(),
                session,
                inscription.getModuleTenant().getModule().getNom()
        );*/

        try {
            emailService.sendReservationEmail(
                    candidat.getEmailProfessionnel(),
                    session,
                    inscription.getModuleTenant().getModule().getNom()
            );
        } catch (Exception e) {
            System.err.println("Erreur envoi email: " + e.getMessage());
        }
    }
}
