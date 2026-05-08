package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Notification;
import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.NotificationRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository notifRepo;
    @Autowired private UserRepository userRepo;

    public void notifyAllAdminTenants(String titre, String msg) {
        List<Utilisateur> admins = userRepo.findByRole(Role.adminTenant);
        admins.forEach(admin -> {
            Notification n = Notification.builder()
                    .destinataire(admin)
                    .titre(titre)
                    .message(msg)
                    .dateCreation(LocalDateTime.now())
                    .lu(false)
                    .build();
            notifRepo.save(n);
        });
    }

    public void notifyDirecteursByTenant(Long tenantId, String titre, String msg) {
        List<Utilisateur> directeurs = userRepo.findByRoleAndTenant_IdTenant(Role.directeurEtab, tenantId);

        directeurs.forEach(dir -> {
            Notification n = Notification.builder()
                    .destinataire(dir)
                    .titre(titre)
                    .message(msg)
                    .dateCreation(LocalDateTime.now())
                    .lu(false)
                    .build();
            notifRepo.save(n);
        });
    }

    private void saveNotif(Utilisateur user, String titre, String msg) {
        Notification n = Notification.builder()
                .destinataire(user)
                .titre(titre)
                .message(msg)
                .dateCreation(LocalDateTime.now())
                .lu(false)
                .build();
        notifRepo.save(n);
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notifRepo.findByDestinataire_IdUtilisateurOrderByDateCreationDesc(userId);
    }

    public void markAsRead(Long notificationId) {
        notifRepo.findById(notificationId).ifPresent(n -> {
            n.setLu(true);
            notifRepo.save(n);
        });
    }

    public void deleteNotification(Long notificationId) {
        if (notifRepo.existsById(notificationId)) {
            notifRepo.deleteById(notificationId);
        }
    }
}
