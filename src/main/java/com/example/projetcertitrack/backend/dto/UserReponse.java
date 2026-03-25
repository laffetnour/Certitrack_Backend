package com.example.projetcertitrack.backend.dto;

import com.example.projetcertitrack.backend.entity.Role;
import com.example.projetcertitrack.backend.entity.Specialite;
import com.example.projetcertitrack.backend.entity.Tenant;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserReponse {
    private Long id;
    private String nom;
    private String prenom;
    private String username; // emailProfessionnel
    private String nomEtablissement;
    private List<EtablissementDto> etablissements; // <- au lieu de String nomEtablissement
    private Role role;
    private boolean statut; // On garde le nom 'statut' cohérent avec l'entité
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNais;
    private Specialite specialite;



}
