package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class ReservationRequest {

    private Long inscriptionId;
    private Long sessionExamenId;
    private String usernameCertiport;
}