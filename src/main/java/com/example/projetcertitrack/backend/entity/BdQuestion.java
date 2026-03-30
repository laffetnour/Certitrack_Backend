package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bdQuestion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BdQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idQuestion;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String texte;

    private String image; // Stocke le nom du fichier ou l'URL

    @Builder.Default
    @Column(nullable = false)
    private boolean desactivee = false; // Par défaut active (false pour désactivée)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficultee difficultee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private typeQuestion type;

    // --- RELATIONS ---

    /**
     * Une question appartient à une et une seule CategorieQuestion.
     * nullable = false garantit qu'une question est toujours classée.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categorie_question", nullable = false)
    private CategorieQuestion categorieQuestion;

    /**
     * Une question contient 1 ou plusieurs BdReponse.
     * cascade = ALL : Si on enregistre/supprime une question, on fait de même pour ses réponses.
     * orphanRemoval = true : Si on retire une réponse de la liste, elle est supprimée de la BDD.
     */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    @Builder.Default
    private List<BdReponse> reponses = new ArrayList<>();

    // Méthode utilitaire pour ajouter une réponse proprement
    public void addReponse(BdReponse reponse) {
        reponses.add(reponse);
        reponse.setQuestion(this);
    }
}