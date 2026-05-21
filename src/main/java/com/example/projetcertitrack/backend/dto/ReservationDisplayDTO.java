package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ReservationDisplayDTO
{
    private Long id;
    private String nomCandidat;
    private String prenomCandidat;
    private String emailCandidat;
    private String usernameCertiport;
    private String nomModule;
    private String nomSession;
    private LocalDateTime dateExamen;
    private LocalDateTime dateReservation;
}
