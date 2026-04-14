package com.example.projetcertitrack.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionInscDTO {
    private Long id ;
    private String nomSession;
    private LocalDateTime dateDebutInsc;
    private LocalDateTime dateFinInsc;
    private Long moduleTenantId; // On envoie juste l'ID, pas l'objet
}
