package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequest {
    private String nom;
    private String prenom;
    private String username;
    private LocalDate dateNais;
    private Long specialiteId;
    private Long tenantId;
    private String identifiantSpecifique;
    private Integer nbreEpreuve ;
}