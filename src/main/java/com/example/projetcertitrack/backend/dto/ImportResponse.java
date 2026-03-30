package com.example.projetcertitrack.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportResponse {
    private int successCount;
    private int errorCount;

    private List<Integer> ignoredLines = new ArrayList<>();
    public void addIgnoredLine(int lineNumber) {
        this.ignoredLines.add(lineNumber);
        this.errorCount++;
    }
}
