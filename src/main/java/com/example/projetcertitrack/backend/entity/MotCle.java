package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class MotCle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMotcle;

    private String description;
    @ManyToMany(mappedBy = "motCles")
    @JsonIgnore//*****
    private List<Module> modules;
}
