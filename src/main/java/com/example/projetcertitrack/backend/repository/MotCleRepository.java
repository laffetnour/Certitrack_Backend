package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.MotCle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MotCleRepository extends JpaRepository<MotCle, Long> {

    // Utilisé pour éviter de créer deux fois le même mot-clé dans la table 'mot_cle'
    Optional<MotCle> findByDescription(String description);
}