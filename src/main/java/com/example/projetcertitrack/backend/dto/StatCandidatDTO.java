package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatCandidatDTO {
    private long total;
    private long passed;
    private long failed;
}
