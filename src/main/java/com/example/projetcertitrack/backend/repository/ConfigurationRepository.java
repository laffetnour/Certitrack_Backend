package com.example.projetcertitrack.backend.repository;



import com.example.projetcertitrack.backend.entity.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {
    Optional<Configuration> findByUserIdUtilisateur(Long userId);
}