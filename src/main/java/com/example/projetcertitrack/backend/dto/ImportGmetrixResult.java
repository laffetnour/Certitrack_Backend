package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportGmetrixResult {
    private int total;
    private int success;
    private int errors;
    private List<String> errorLines = new ArrayList<>();
}
