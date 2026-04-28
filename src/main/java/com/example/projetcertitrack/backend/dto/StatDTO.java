package com.example.projetcertitrack.backend.dto;

import lombok.Data;

@Data
public class StatDTO {
    private String label;
    private Long value;

    public StatDTO(String label, Long value) {
        this.label = label;
        this.value = value;
    }
}
