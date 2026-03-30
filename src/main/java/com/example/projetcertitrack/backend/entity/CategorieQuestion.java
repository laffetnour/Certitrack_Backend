package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @ManyToMany(mappedBy = "categories")
    @JsonIgnore // Pour éviter les boucles infinies lors de la sérialisation JSON
    private List<Module> modules;
}