package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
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
    @ManyToOne
    @JoinColumn(name = "specialite_id")
    private Specialite specialite;

}
