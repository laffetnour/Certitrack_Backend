package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ReservationExamen;
import com.example.projetcertitrack.backend.repository.ReservationExamenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailReminderScheduler {

    private final ReservationExamenRepository reservationRepo;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 * * * *") // chaque heure
    public void sendReminders() {

        LocalDateTime now = LocalDateTime.now();

        List<ReservationExamen> reservations = reservationRepo.findAllReservations();

        for (ReservationExamen r : reservations) {

            LocalDateTime exam = r.getSessionExamen().getDateHeureExamen();

            String email = r.getCandidat().getEmailProfessionnel();
            String module = r.getInscription().getModuleTenant().getModule().getNom();

            // 🔔 J-1
            if (exam.minusDays(1).getDayOfMonth() == now.getDayOfMonth()
                    && exam.minusDays(1).getHour() == now.getHour()) {

                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Rappel J-1");
            }

            // 🔔 Jour J
            if (exam.getDayOfMonth() == now.getDayOfMonth()
                    && exam.getHour() == now.getHour()) {

                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Jour de l'examen");
            }

            // 🔔 1 heure avant
            if (exam.minusHours(1).getDayOfMonth() == now.getDayOfMonth()
                    && exam.minusHours(1).getHour() == now.getHour()) {

                emailService.sendReminderEmail(email, r.getSessionExamen(), module, "Dernière heure avant examen");
            }
        }
    }
}