package com.example.projetcertitrack.backend.entity;

import com.example.projetcertitrack.backend.entity.BdQuestion;
import com.example.projetcertitrack.backend.entity.Epreuve;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionEpreuve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer numQuestion;

    @ManyToOne
    @JoinColumn(name = "epreuve_id")
    @JsonBackReference
    private Epreuve epreuve;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private BdQuestion question;
}