package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bdReponses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BdReponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReponse;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texte;

    private String image; // Nom du fichier image ou URL

    @Column(nullable = false)
    private Float score;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_question", nullable = false)
    @JsonBackReference
    @ToString.Exclude // Évite les erreurs de récursion dans les logs
    private BdQuestion question;
}