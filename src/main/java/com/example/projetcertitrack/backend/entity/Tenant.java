package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTenant;
    private String nom;
    private boolean statut;
    private String typeIdentifiant; // "UNIQUE", "CIN", "EMAIL", "AUTRE"
    private String labelIdentifiant; // Le nom affiché (ex: "Matricule", "Code Interne")

    // Pour l'option "AUTRE"
    private Integer longueurIdentifiant;
    private String formatIdentifiant;// "NUMERIC", "ALPHA", "ALPHANUMERIC"


    @Lob
    @Column(name = "logo", columnDefinition = "LONGTEXT")
    private String logo;

    @Lob
    @Column(name = "banniere", columnDefinition = "LONGTEXT")
    private String banniere;


    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Etablissement> etablissements;


    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Utilisateur> utilisateurs;

    //666666666666
    @OneToMany(mappedBy = "tenant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ModuleTenant> moduleTenants;
}
