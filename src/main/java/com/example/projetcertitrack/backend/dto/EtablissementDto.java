package com.example.projetcertitrack.backend.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EtablissementDto {
    private Long id;
    private String nom;
}