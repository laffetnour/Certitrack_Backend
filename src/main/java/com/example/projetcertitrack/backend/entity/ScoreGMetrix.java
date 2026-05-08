package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreGMetrix {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomSimulateur;
    private String mode;
    private Float score;
    private Float scorePercent;
    private String classroom;
    private String codeGmetrix;
    private String duree;

    @Temporal(TemporalType.TIMESTAMP)
    private Date datePassage;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscription_id")

    @JsonIgnoreProperties("scoresGmetrix")
    private Inscription inscription;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dateImportation;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    @JsonIgnoreProperties({"scoresGmetrix", "inscriptions", "epreuves", "etablissements", "motDePasse"})
    private Candidat candidat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etablissement_id", nullable = false)
    private Etablissement etablissement;
}