package com.example.projetcertitrack.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InscriptionGmetrixDTO {

    private Long inscriptionId;
    private String module;
    private String session;
    private Long moduleTenantId;
    private Float scoreGmetrix;
    private Integer seuilScore;

    private boolean peutReserverExamen;


    // 🔥 AJOUT ICI pour le réservation
    private Long sessionExamenId;
    private boolean dejaReserve;
    private LocalDateTime dateReservation;
    private String etatSessionExamen;

    private boolean eligibleGmetrix;
    private boolean sessionDisponible;
    private boolean sessionOuverte;


    // --- AJOUTEZ CETTE LIGNE ---
    private boolean memeEtablissement;

}
