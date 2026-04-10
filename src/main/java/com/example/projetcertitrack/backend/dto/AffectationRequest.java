package com.example.projetcertitrack.backend.dto;



import lombok.Data;
import java.util.List;

@Data
public class AffectationRequest {
    private List<Long> specialiteIds;
    private List<Long> moduleTenantIds;
    private String modeAffichage; // "FIXE" ou "PLUS_AUTRE"
    private String ajoutePar;     // Nom de l'admin/directeur connecté
}
