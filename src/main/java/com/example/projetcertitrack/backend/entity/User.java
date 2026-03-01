package com.example.projetcertitrack.backend.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    @Column(unique = true)
    private String username; // email

    private String password;

    @Column(name = "nom_etablissement")
    private String nomEtablissement;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean enabled = false;



}