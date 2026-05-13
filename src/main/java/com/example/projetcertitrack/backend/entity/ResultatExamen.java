package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class ResultatExamen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer score;
    private String nomExamen;
    private String resultat;
    private String proctorName;
    private LocalDateTime dateExamen;

    @OneToOne
    @JoinColumn(name = "reservation_id")
    private ReservationExamen reservation;
}
