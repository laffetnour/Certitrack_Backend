package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;



@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionExamen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomExamen;
    private LocalDateTime dateHeureExamen;
    private Integer heuresAvantFermeture;
    private Integer capacite;
    private String centreExamen;
    private String langue;
    private String codeAcces;

    @Enumerated(EnumType.STRING)
    private EtatSessionExamen etat;


   /* @ManyToOne
    @JoinColumn(name = "module_tenant_id")
    @JsonIgnoreProperties("sessionsExamens")
    private ModuleTenant moduleAutorise;*/

    @ManyToOne
    @JoinColumn(name = "module_id")
    private Module module;

    @OneToMany(mappedBy = "sessionExamen")
    @JsonIgnore
    private List<ReservationExamen> reservations;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etablissement_id")
    private Etablissement etablissement;


    public int getPlacesRestantes() {
        int nbReservations = (reservations != null) ? reservations.size() : 0;
        return capacite - nbReservations;
    }

    public int getNbReservations() {
        return (reservations != null) ? reservations.size() : 0;
    }



}
