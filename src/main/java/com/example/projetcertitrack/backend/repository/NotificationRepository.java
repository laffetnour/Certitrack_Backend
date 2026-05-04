package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Notification;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByDestinataire_IdUtilisateurOrderByDateCreationDesc(Long idUtilisateur);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.destinataire.idUtilisateur = :idUtilisateur AND n.lu = false")
    long countUnreadNotifications(Long idUtilisateur);

    }
