package com.example.projetcertitrack.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ResultatSessionDTO {

    private String nom;
    private String prenom;
    private String email;
    private String identifiantSpecifique;

    private LocalDate dateNaissance;
    private Integer age;
    private String specialite;
    private LocalDate dateDebutSession;
    private LocalDate dateFinSession;

    private String module; // 🔥 IMPORTANT

    private Float score;
    private Integer duree;
    private String status;


    private LocalDateTime datePassageEpreuve;
    private LocalDateTime dateInscription;

    private String session; // pour affichage
}