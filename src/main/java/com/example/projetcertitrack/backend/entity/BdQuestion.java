package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

/*@Entity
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

    private String image;

    @Builder.Default
    @Column(nullable = false)
    private boolean desactivee = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficultee difficultee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private typeQuestion type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NatureQuestion nature;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categorie_question", nullable = false)
    @JsonProperty("categorieQuestion")
    @JsonIgnoreProperties("questions")
    private CategorieQuestion categorieQuestion;


    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    @Builder.Default
    private List<BdReponse> reponses = new ArrayList<>();


    public void addReponse(BdReponse reponse) {
        reponses.add(reponse);
        reponse.setQuestion(this);
    }
}*/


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

    private String image;

    @Column(nullable = true)
    private Float note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficultee difficultee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private typeQuestion type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NatureQuestion nature;

    @Column(nullable = false)
    private boolean statut = true; // true = actif, false = inactif


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_module", nullable = true)
    @JsonIgnoreProperties("questions")
    private Module module;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<BdReponse> reponses = new ArrayList<>();


}