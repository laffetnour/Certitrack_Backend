package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
@Data
@Entity
@EqualsAndHashCode(callSuper = true)
public class Candidat extends Utilisateur{
    private Integer nbreEpreuve ;

    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL)
    private List<Inscription> inscriptions;
//ajouter
    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL)
    private List<Epreuve> epreuves;

}
