package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ReservationExamen;
import com.example.projetcertitrack.backend.repository.ReservationExamenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailReminderScheduler
{

    private final ReservationExamenRepository reservationRepo;
    private final EmailService emailService;

    @Scheduled(cron = "0 * * * * *")
    public void sendReminders()
    {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<ReservationExamen> reservations = reservationRepo.findAllReservations();

        for (ReservationExamen r : reservations)
        {
            LocalDateTime exam = r.getSessionExamen().getDateHeureExamen().truncatedTo(ChronoUnit.MINUTES);
            String email = r.getCandidat().getEmailProfessionnel();
            String module = r.getInscription().getModuleTenant().getModule().getNom();

            if (now.plusDays(1).equals(exam)) {
                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Rappel J-1");
            }


            if (now.toLocalDate().equals(exam.toLocalDate()) && now.getHour() == 0 && now.getMinute() == 0) {

                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Jour de l'examen");
            }

            
            if (now.plusHours(1).equals(exam)) {
                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Dernière heure avant examen");
            }
        }
    }
}