package com.example.projetcertitrack.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data

public class SessionInscDTO {
    private Long id;
    private String nomSession;
    private Date dateDebutInsc;
    private Date dateFinInsc;
    private Integer dureeMax;
    private Integer nbreQuestionTechnique;
    private List<Long> modulesTenantsIds;
}
