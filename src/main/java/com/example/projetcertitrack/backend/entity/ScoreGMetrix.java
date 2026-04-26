package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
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

    private String nomSimulateur;   // Index 1 (Test)
    private String mode;            // Index 7 (Mode)
    private Float score;            // Index 9 (Score)
    private Float scorePercent;     // Index 8 (ScorePercent)
    private String classroom;       // Index 10 (Classroom)
    private String codeGmetrix;     // Index 11 (Code)
    private String duree;           // Index 12 (ElapsedTimeSpan)

    @Temporal(TemporalType.TIMESTAMP)
    private Date datePassage;       // Index 6 (CompleteDate)

    /*@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscription_id")
    private Inscription inscription;*/

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscription_id")
    //@JsonIgnore
    @JsonIgnoreProperties("scoresGmetrix")
    private Inscription inscription;

    /*@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    @JsonIgnoreProperties({"scoresGmetrix", "inscriptions", "epreuves", "etablissements"}) // On ne veut que les infos de base du candidat
    private Candidat candidat;*/

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id", nullable = false)
    @JsonIgnoreProperties({"scoresGmetrix", "inscriptions", "epreuves", "etablissements", "motDePasse"})
    private Candidat candidat;
}