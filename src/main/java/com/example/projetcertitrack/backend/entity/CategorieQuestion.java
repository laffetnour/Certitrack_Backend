package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(length = 500)
    private String description;

    public CategorieQuestion(String nom) {
        this.nom = nom;
    }

    @ManyToMany(mappedBy = "categories")
    @JsonIgnore
    private List<Module> modules;

    //@OneToMany(mappedBy = "categorieQuestion")
    //@JsonIgnore
    @OneToMany(mappedBy = "categorieQuestion", fetch = FetchType.LAZY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<BdQuestion> questions;
}