package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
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

    @JsonBackReference
    private categorieModule categorieModule;

    @JsonProperty("nomCategorie")
    public String getNomCategorie() {
        return (categorieModule != null) ? categorieModule.getNom() : null;
    }

    // ASTUCE : On permet aussi de recevoir l'ID pour le POST/PUT
    @JsonProperty("idCategorie")
    public Long getIdCategorie() {
        return (categorieModule != null) ? categorieModule.getId() : null;
    }

    //@ManyToMany
    //@ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})//*******
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})//***
    @JoinTable(
            name = "module_motcle",
            joinColumns = @JoinColumn(name = "module_id"),
            inverseJoinColumns = @JoinColumn(name = "motcle_id")
    )
    private List<MotCle> motCles;

    // Dans Module.java
    @ManyToMany
    @JoinTable(
            name = "module_categorie_question",
            joinColumns = @JoinColumn(name = "module_id"),
            inverseJoinColumns = @JoinColumn(name = "categorie_id")
    )
    private List<CategorieQuestion> categories;
}
