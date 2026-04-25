package com.example.projetcertitrack.backend.dto;

import com.example.projetcertitrack.backend.entity.StatusEpreuve;

import java.util.Date;

public class EpreuveSimpleDTO {
    public Long idEpreuve;
    public Date dhEpreuve;
    public Float score;
    public Integer duree;
    public StatusEpreuve status;
    public Long sessionId;
    public Long moduleTenantId;
}