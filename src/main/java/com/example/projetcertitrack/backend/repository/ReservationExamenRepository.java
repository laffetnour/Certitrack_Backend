package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Inscription;
import com.example.projetcertitrack.backend.entity.ReservationExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ReservationExamenRepository extends JpaRepository<ReservationExamen, Long> {

    Optional<ReservationExamen> findByInscription(Inscription inscription);

    @Query("SELECT r FROM ReservationExamen r")
    List<ReservationExamen> findAllReservations();

}
