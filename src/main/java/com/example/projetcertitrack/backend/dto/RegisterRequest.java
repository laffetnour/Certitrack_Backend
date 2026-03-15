package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String nom;
    private String prenom;
    private String username; // email
    private String password;
    private Long etablissementId;
    private Long specialiteId;   // AJOUT

    private String dateNais;

    private String numTel;
    private String emailPersonnel;
}
