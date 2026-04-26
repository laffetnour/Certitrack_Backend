package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ScoreDTO {

    private Long id;
    private String candidatNom;
    private String candidatPrenom;
    private String session;
    private String module;
    private String test;
    private Float score;
    private Float percent;
    private String mode;
    private Date date;
}
