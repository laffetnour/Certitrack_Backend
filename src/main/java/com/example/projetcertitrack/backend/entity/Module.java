package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idModule;

    private String nom;
    private Float seuilScore;
    private  Integer dureeQCM;
    private boolean disponibilite;

    @ManyToOne
    @JoinColumn(name = "categorie_id", nullable = false)
    private categorieModule categorieModule;

    @ManyToMany
    @JoinTable(
            name = "module_motcle",
            joinColumns = @JoinColumn(name = "module_id"),
            inverseJoinColumns = @JoinColumn(name = "motcle_id")
    )
    private List<MotCle> motCles;
}
