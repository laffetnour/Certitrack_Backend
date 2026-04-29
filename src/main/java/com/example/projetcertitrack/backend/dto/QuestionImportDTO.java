
package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class QuestionImportDTO {
    private String texte;
    private String image;
    private String note;
    private String difficultee;
    private String type;
    private String nature;
    private String reponses;


}
