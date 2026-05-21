package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ReservationDisplayDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import com.example.projetcertitrack.backend.repository.ReservationExamenRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationExamenService
{

    private final ReservationExamenRepository reservationRepo;
    private final InscriptionRepository inscriptionRepo;
    private final SessionExamenRepository sessionRepo;
    private final EmailService emailService;
    private final SessionExamenService sessionExamenService;

    @Transactional
    public void reserver(Long inscriptionId, Long sessionExamenId, String usernameCertiport)
    {

        Inscription inscription = inscriptionRepo.findById(inscriptionId)
                .orElseThrow(() -> new RuntimeException("Inscription introuvable"));

        if (inscription.getReservationExamen() != null)
        {
            throw new RuntimeException("Cette inscription a déjà une réservation.");
        }
        SessionExamen session = sessionRepo.findById(sessionExamenId)
                .orElseThrow(() -> new RuntimeException("Session examen introuvable"));

        sessionExamenService.mettreAJourEtat(session);

        if (session.getEtat() == EtatSessionExamen.CLOTUREE)
        {
            throw new RuntimeException("La session est complète ou le délai de réservation est dépassé.");
        }

        if (usernameCertiport == null || usernameCertiport.trim().isEmpty())
        {
            throw new RuntimeException("Email obligatoire");
        }

        if (!usernameCertiport.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
        {
            throw new RuntimeException("Format email invalide");
        }

        if (session.getEtat() != EtatSessionExamen.EN_COURS)
        {
            throw new RuntimeException("Les réservations ne sont pas encore ouvertes");
        }

        ReservationExamen reservation = new ReservationExamen();

        reservation.setInscription(inscription);
        reservation.setSessionExamen(session);
        reservation.setUsernameCertiport(usernameCertiport);
        Utilisateur u = inscription.getCandidat();
        u = (Utilisateur) Hibernate.unproxy(u);
        if (!(u instanceof Candidat candidat))
        {
            throw new RuntimeException(
                    "L'utilisateur lié à l'inscription n'est pas un candidat. Type réel = "
                            + u.getClass().getName()
            );
        }

        reservation.setCandidat(candidat);

        reservationRepo.save(reservation);

        inscription.setReservationExamen(reservation);
        try
        {
            emailService.sendReservationEmail(
                    candidat.getEmailProfessionnel(),
                    session,
                    inscription.getModuleTenant().getModule().getNom()
            );
        }
        catch (Exception e)
        {
            System.err.println("Erreur envoi email: " + e.getMessage());
        }
    }

    public List<ReservationDisplayDTO> getReservations(Long etabId, Long sessionId)
    {
        List<ReservationExamen> reservations;

        if (sessionId != null)
        {
            reservations = reservationRepo.findByEtablissementAndSession(etabId, sessionId);
        }
        else
        {
            reservations = reservationRepo.findByEtablissement(etabId);
        }

        return reservations.stream().map(r -> new ReservationDisplayDTO(
                r.getId(),
                r.getCandidat().getNom(),
                r.getCandidat().getPrenom(),
                r.getCandidat().getEmailProfessionnel(),
                r.getUsernameCertiport(),
                r.getSessionExamen().getModule().getNom(),
                r.getSessionExamen().getNomExamen(),
                r.getSessionExamen().getDateHeureExamen(),
                r.getDateReservation()
        )).collect(Collectors.toList());
    }
}
