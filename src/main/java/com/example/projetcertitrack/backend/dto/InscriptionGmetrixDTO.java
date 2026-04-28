package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class InscriptionGmetrixDTO {

    private Long inscriptionId;
    private String module;
    private String session;
    private Long moduleTenantId;
    private Float scoreGmetrix;
    private Integer seuilScore;

    private boolean peutReserverExamen;
}
