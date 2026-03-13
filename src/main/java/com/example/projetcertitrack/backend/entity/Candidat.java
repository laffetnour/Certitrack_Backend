package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.util.List;

@Entity
public class Candidat extends Utilisateur{
    private Integer nbreEpreuve ;

    @OneToMany(mappedBy = "candidat")
    private List<Inscription> inscriptions;

}
