package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInscription;

    @CreationTimestamp
    private LocalDateTime dhCreation;

    private Date dateApprobation;
    private boolean approuvee;
    @ManyToOne
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    @ManyToOne
    @JoinColumn(name = "session_test_id", nullable = false)
    private SessionTest sessionTest;
}
