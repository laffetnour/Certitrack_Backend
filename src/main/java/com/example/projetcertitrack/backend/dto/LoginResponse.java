package com.example.projetcertitrack.backend.dto;

import com.example.projetcertitrack.backend.entity.Contact;
import com.example.projetcertitrack.backend.entity.Etablissement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class LoginResponse {
    private Long idUtilisateur;
    private Long idTenant;
    private String username;
    private String role;
    private boolean statut;
    private String token;
    private String nom;
    private String prenom;
    //private List<Etablissement> etablissements;
    private Etablissement etablissement;
    private List<Contact> contacts;
    private String photo;

    private String tenantLogo;
    private String tenantBanniere;

}