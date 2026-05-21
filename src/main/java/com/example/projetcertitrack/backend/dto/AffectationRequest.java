package com.example.projetcertitrack.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class AffectationRequest {
    private List<Long> specialiteIds;
    private List<Long> moduleTenantIds;
    private String modeAffichage;
    private String ajoutePar;
}
