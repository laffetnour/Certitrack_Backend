package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.Notification;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.NotificationRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;
    @Autowired
    private  UserRepository userRepository;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getMyNotifications(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        long count = notificationService.getUserNotifications(userId).stream()
                .filter(n -> !n.isLu())
                .count();
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/simulateur/{userId}")
    public ResponseEntity<String> testSimulateurNotif(@PathVariable Long userId) {
        Utilisateur user = userRepository.findById(userId).orElseThrow();
        notificationService.notifyCandidatSimulateurSuccess(user, "Microsoft Excel Expert", 850.0);
        return ResponseEntity.ok("Notification de simulateur envoyée.");
    }

    @PostMapping("/examen/{userId}")
    public ResponseEntity<String> testExamenNotif(@PathVariable Long userId) {
        Utilisateur user = userRepository.findById(userId).orElseThrow();
        notificationService.notifyCandidatResultatExamen(user, "AZ-900 Azure Fundamentals", "PASS", 900.0);
        return ResponseEntity.ok("Notification de résultat d'examen envoyée.");
    }
}
