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
    private LocalDate dateNaissance;

    private Integer age;

    // avec test seulement
    private Integer duree;
    private Float score;
    private String status;
    private LocalDateTime dateInscription;
}
