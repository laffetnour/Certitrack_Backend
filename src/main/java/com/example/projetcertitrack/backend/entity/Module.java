package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idModule;

    private String nom;

    private boolean disponibilite;

    @ManyToOne
    @JoinColumn(name = "categorie_id", nullable = false)

    @JsonBackReference
    private categorieModule categorieModule;

    @JsonProperty("nomCategorie")
    public String getNomCategorie() {
        return (categorieModule != null) ? categorieModule.getNom() : null;
    }


    @JsonProperty("idCategorie")
    public Long getIdCategorie() {
        return (categorieModule != null) ? categorieModule.getId() : null;
    }


    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "module_motcle",
            joinColumns = @JoinColumn(name = "module_id"),
            inverseJoinColumns = @JoinColumn(name = "motcle_id")
    )
    private List<MotCle> motCles;




    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<BdQuestion> questionsTechniques;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private List<ModuleTenant> moduleTenants;

    @OneToMany(mappedBy = "module")
    @JsonIgnore
    private List<SessionExamen> sessionsExamens;
}
