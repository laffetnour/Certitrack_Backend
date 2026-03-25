package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;
@Data
@Entity
public class Specialite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSpecialite;

    private  String nom;
    private boolean statut = true; // ACTIF / INACTIF

    @ManyToMany(mappedBy = "specialites")
    @JsonIgnore
    private List<Etablissement> etablissements;
}
