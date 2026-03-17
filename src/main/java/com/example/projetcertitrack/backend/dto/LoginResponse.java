package com.example.projetcertitrack.backend.dto;

import com.example.projetcertitrack.backend.entity.Etablissement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class LoginResponse {
    private String username;
    private String role;
    private boolean statut;
    private String token;
    private String nom;            // AJOUT
    private String prenom;         // AJOUT
    private List<Etablissement> etablissements; // AJOUT

}