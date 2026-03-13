package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Specialite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSpecialite;

    private  String nom;

    @ManyToMany(mappedBy = "specialites")
    private List<Etablissement> etablissements;
}
