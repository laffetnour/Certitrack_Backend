package com.example.projetcertitrack.backend.dto;

import lombok.NoArgsConstructor;
import lombok.Data;

@Data
@NoArgsConstructor
public class ModuleStatDTO
{
    private String nomModule;
    private long totalInscriptions;
    private double taux;

    public ModuleStatDTO(String nomModule, long totalInscriptions)
    {
        this.nomModule = nomModule;
        this.totalInscriptions = totalInscriptions;
    }

    public ModuleStatDTO(String nomModule, double taux)
    {
        this.nomModule = nomModule;
        this.taux = taux;
    }
}