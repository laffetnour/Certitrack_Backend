package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ImportResponse;
import com.example.projetcertitrack.backend.entity.BdQuestion;
import com.example.projetcertitrack.backend.service.BdQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/questions")
@RequiredArgsConstructor
public class BdQuestionController {

    private final BdQuestionService service;

    @GetMapping("/all")
    public List<BdQuestion> getAll() {
        return service.getAllQuestions();
    }
    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importCSV(@RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(service.importQuestions(file));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
