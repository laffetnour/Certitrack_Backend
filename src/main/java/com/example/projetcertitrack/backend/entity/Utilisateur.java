package com.example.projetcertitrack.backend.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
    @Lob
    @Column(name = "photo", columnDefinition = "LONGTEXT")
    private String photo;

    @CreationTimestamp
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean statut = false;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Contact> contacts;

    /*@ManyToMany (fetch = FetchType.EAGER)
    @JoinTable(
            name = "utilisateur_etablissement",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "etablissement_id")
    )
    private List<Etablissement> etablissements;*/

    @ManyToOne
    @JoinColumn(name = "etablissement_id", nullable = true)
    private Etablissement etablissement;

    /*@ManyToOne
    @JoinColumn(name = "specialite_id")
    private Specialite specialite;*/



    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<Configuration> configurationsGerees;

    @OneToMany(mappedBy = "destinataire", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Notification> notifications;





}