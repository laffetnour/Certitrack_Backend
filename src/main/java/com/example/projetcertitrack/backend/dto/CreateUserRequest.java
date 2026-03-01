package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserRequest {
    private String nom;
    private String prenom;
    private String username;
    private String password;
    private String nomEtablissement;
}
