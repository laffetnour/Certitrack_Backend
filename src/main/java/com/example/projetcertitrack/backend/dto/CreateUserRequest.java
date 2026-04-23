package com.example.projetcertitrack.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserRequest {
    private String nom;
    private String prenom;
    private String username;
    private String password;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNais;

    private String identifiantSpecifique;
    private Long specialiteId;
    private Long etablissementId;
}
