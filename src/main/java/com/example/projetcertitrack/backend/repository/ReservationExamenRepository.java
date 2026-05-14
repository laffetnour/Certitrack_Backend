package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Inscription;
import com.example.projetcertitrack.backend.entity.ReservationExamen;
import com.example.projetcertitrack.backend.entity.ResultatExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationExamenRepository extends JpaRepository<ReservationExamen, Long> {

    Optional<ReservationExamen> findByInscription(Inscription inscription);

    @Query("SELECT r FROM ReservationExamen r")
    List<ReservationExamen> findAllReservations();

    @Query("SELECT r FROM ReservationExamen r " +
            "WHERE r.sessionExamen.etablissement.id = :etabId " +
            "ORDER BY r.dateReservation DESC")
    List<ReservationExamen> findByEtablissement(Long etabId);

    @Query("SELECT r FROM ReservationExamen r " +
            "WHERE r.sessionExamen.etablissement.id = :etabId " +
            "AND r.sessionExamen.id = :sessionId " +
            "ORDER BY r.dateReservation DESC")
    List<ReservationExamen> findByEtablissementAndSession(Long etabId, Long sessionId);

    @Query("SELECT r.inscription.moduleTenant.module.nom, " +
            "COUNT(r), " +
            "SUM(CASE WHEN res.resultat = 'Pass' THEN 1 ELSE 0 END) " +
            "FROM ReservationExamen r " +
            "LEFT JOIN r.resultat res " +
            "WHERE YEAR(r.dateReservation) = :annee " +
            "GROUP BY r.inscription.moduleTenant.module.nom")
    List<Object[]> getStatsByYear(@Param("annee") int annee);



}
