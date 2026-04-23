package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String nom;
    private String prenom;
    private String username;
    private String password;
    private Long etablissementId;
    private Long specialiteId;

    private String dateNais;

    private String numTel;
    private String emailPersonnel;
    private String verificationCode;
    private String identifiantSpecifique;
}
