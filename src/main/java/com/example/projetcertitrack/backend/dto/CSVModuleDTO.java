package com.example.projetcertitrack.backend.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class CSVModuleDTO {
    @CsvBindByName(column = "nom")
    private String nom;


    @CsvBindByName(column = "categorieNom")
    private String categorieNom;

    @CsvBindByName(column = "motsCles")
    private String motsCles;

}