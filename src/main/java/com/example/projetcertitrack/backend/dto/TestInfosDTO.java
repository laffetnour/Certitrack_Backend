package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TestInfosDTO {
    private String moduleNom;
    private Integer duree;
    private Integer nbQuestions;
}
