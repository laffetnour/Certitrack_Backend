package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
    private boolean statut = true;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_module", nullable = true)
    @JsonIgnoreProperties("questions")
    private Module module;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<BdReponse> reponses = new ArrayList<>();


}