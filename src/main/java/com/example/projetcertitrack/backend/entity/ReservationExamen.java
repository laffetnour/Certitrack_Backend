package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class ReservationExamen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    private LocalDateTime dateReservation;

    private String usernameCertiport;


    @ManyToOne
    @JoinColumn(name = "candidat_id")
    private Candidat candidat;

    @ManyToOne
    @JoinColumn(name = "session_examen_id")
    @JsonIgnore
    private SessionExamen sessionExamen;

    @OneToOne
    @JoinColumn(name = "inscription_id", nullable = false, unique = true)
    private Inscription inscription;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL)
    private ResultatExamen resultat;

}
