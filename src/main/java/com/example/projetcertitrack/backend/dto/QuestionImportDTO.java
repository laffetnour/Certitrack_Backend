
package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class QuestionImportDTO {
    private String texte;
    private String image;
    private String note;
    private String difficultee;
    private String type; // choixMultiple ou choixUnique
    private String nature;  // technique ou comportementale
    private String reponses; // Format: "TexteReponse1|Score1;TexteReponse2|Score2"


}
