package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Epreuve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEpreuve;

    private Date dhEpreuve;
    private Float score;
    private Integer duree;
    @Enumerated(EnumType.STRING)
    private StatusEpreuve status;

    // 🔹 candidat (1..1)
    @ManyToOne
    @JoinColumn(name = "candidat_id", nullable = false)
    private Candidat candidat;

    // 🔹 session (1..1)
    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    // 🔹 questions (table association)
    @OneToMany(mappedBy = "epreuve", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<QuestionEpreuve> questions = new ArrayList<>();

    // 🔹 réponses choisies (table association)
    @OneToMany(mappedBy = "epreuve", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Choix> choix = new ArrayList<>();
}
