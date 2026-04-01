package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.MotCle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MotCleRepository extends JpaRepository<MotCle, Long> {


    Optional<MotCle> findByDescription(String description);
}