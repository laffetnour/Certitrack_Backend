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
public class NotificationService
{
    @Autowired
    private NotificationRepository notifRepo;
    @Autowired private UserRepository userRepo;

    public void notifyAllAdminTenants(String titre, String msg)
    {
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

    public void notifyDirecteursByTenant(Long tenantId, String titre, String msg)
    {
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

    private void saveNotif(Utilisateur user, String titre, String msg)
    {
        Notification n = Notification.builder()
                .destinataire(user)
                .titre(titre)
                .message(msg)
                .dateCreation(LocalDateTime.now())
                .lu(false)
                .build();
        notifRepo.save(n);
    }

    public List<Notification> getUserNotifications(Long userId)
    {
        return notifRepo.findByDestinataire_IdUtilisateurOrderByDateCreationDesc(userId);
    }

    public void markAsRead(Long notificationId)
    {
        notifRepo.findById(notificationId).ifPresent(n -> {
            n.setLu(true);
            notifRepo.save(n);
        });
    }

    public void deleteNotification(Long notificationId)
    {
        if (notifRepo.existsById(notificationId)) {
            notifRepo.deleteById(notificationId);
        }
    }

    public void notifyCandidatSimulateurSuccess(Utilisateur candidat, String nomModule, Double score)
    {
        String titre = "Félicitations ! Score simulateur atteint";
        String msg = String.format(
                "Votre score de simulateur pour le module '%s' est de %.2f. " +
                        "Vous avez atteint le seuil requis ! Vous pourrez réserver votre place dès qu'une session d'examen sera ouverte.",
                nomModule, score
        );
        saveNotif(candidat, titre, msg);
    }


    public void notifyCandidatResultatExamen(Utilisateur candidat, String nomModule, String resultat, Double score)
    {
        String status = resultat.toUpperCase().equals("PASS") ? "réussi" : "échoué";
        String titre = "Nouveau résultat d'examen disponible";
        String msg = String.format(
                "Le résultat de votre examen pour le module '%s' a été importé. " +
                        "Score : %.2f | Résultat : %s.",
                nomModule, score, status
        );
        saveNotif(candidat, titre, msg);
    }
}
