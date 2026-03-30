package com.example.projetcertitrack.backend.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class CSVModuleDTO {
    @CsvBindByName(column = "nom")
    private String nom;

    @CsvBindByName(column = "seuilScore")
    private Float seuilScore;

    @CsvBindByName(column = "dureeQCM")
    private Integer dureeQCM;

    @CsvBindByName(column = "categorieNom")
    private String categorieNom;

    @CsvBindByName(column = "motsCles")
    private String motsCles; // Format attendu: "java;spring;sql"

    @CsvBindByName(column = "catQuestions")
    private String catQuestions; // Format attendu: "Technique;Theorie"
}