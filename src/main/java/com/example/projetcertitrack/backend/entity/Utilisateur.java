package com.example.projetcertitrack.backend.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "Utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUtilisateur;

    private String nom;
    private String prenom;
    @Column(unique = true)
    private String emailProfessionnel;

    private String motDePasse;

    private LocalDate dateNais;

    @CreationTimestamp
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean statut = false;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL)
    private List<Contact> contacts;

    @ManyToMany (fetch = FetchType.EAGER)
    @JoinTable(
            name = "utilisateur_etablissement",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "etablissement_id")
    )
    private List<Etablissement> etablissements;
//ajouter---
    @ManyToOne
    @JoinColumn(name = "specialite_id")
    private Specialite specialite;

    // --- À AJOUTER DANS UTILISATEUR.JAVA ---

    @ManyToOne
    @JoinColumn(name = "tenant_id") // Cette colonne sera créée dans ta table Utilisateur
    private Tenant tenant;





}