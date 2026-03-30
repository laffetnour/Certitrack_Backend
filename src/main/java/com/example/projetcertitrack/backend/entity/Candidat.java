package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;
@Data
@Entity
public class Candidat extends Utilisateur{
    private Integer nbreEpreuve ;

    @OneToMany(mappedBy = "candidat")
    private List<Inscription> inscriptions;

}
