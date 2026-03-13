package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTenant;
    private String nom;
    private boolean statut;

    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL)
    private List<Etablissement> etablissements;
}
