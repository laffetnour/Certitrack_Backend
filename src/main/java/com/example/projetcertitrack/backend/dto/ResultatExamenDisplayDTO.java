package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ResultatExamenDisplayDTO {
    private Long id;
    private String nomCompletCandidat;
    private String usernameCertiport;
    private String nomExamen;
    private Integer score;
    private String resultat;
    private String proctorName;
    private LocalDateTime dateExamen;
}