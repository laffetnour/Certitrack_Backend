package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    private String identifiantSpecifique;

    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Inscription> inscriptions;

    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Epreuve> epreuves;

    @OneToMany(mappedBy = "candidat", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<ScoreGMetrix> scoresGmetrix;

}
