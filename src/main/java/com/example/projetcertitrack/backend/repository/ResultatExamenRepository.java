package com.example.projetcertitrack.backend.repository;


import com.example.projetcertitrack.backend.entity.ResultatExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultatExamenRepository extends JpaRepository<ResultatExamen, Long> {

    Optional<ResultatExamen> findByReservationId(Long reservationId);
    boolean existsByReservationId(Long reservationId);
    @Query("SELECT r FROM ResultatExamen r WHERE r.reservation.sessionExamen.id = :sessionId")
    List<ResultatExamen> findBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT r FROM ResultatExamen r " +
            "WHERE r.reservation.candidat.id = :candidatId " +
            "ORDER BY r.reservation.sessionExamen.dateHeureExamen DESC")
    List<ResultatExamen> findByCandidatId(@Param("candidatId") Long candidatId);

    @Query("SELECT r FROM ResultatExamen r " +
            "JOIN r.reservation res " +
            "JOIN res.inscription i " +
            "JOIN i.moduleTenant mt " +
            "JOIN mt.module m " +
            "WHERE res.candidat.id = :candidatId " +
            "ORDER BY r.dateExamen DESC")
    List<ResultatExamen> findAllResultsByCandidat(@Param("candidatId") Long candidatId);

    List<ResultatExamen> findByReservation_Candidat_EmailProfessionnel(String email);

}