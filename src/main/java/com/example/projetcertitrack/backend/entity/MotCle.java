package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class MotCle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMotcle;

    private String description;
    @ManyToMany(mappedBy = "motCles")
    private List<Module> modules;
}
