package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class QuestionImportDTO {
    private String texte;
    private String image;
    private String difficultee;
    private String type;
    private String nature; // ✅ AJOUT
    private String categorie;
    private String reponses;
}
