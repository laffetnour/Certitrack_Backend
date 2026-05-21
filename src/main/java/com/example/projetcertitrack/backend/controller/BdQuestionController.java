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
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class BdQuestionController {

    private final BdQuestionService service;

    @GetMapping("/all")
    public List<BdQuestion> getAll()
    {
        return service.getAllQuestions();
    }

    @GetMapping("/module/{moduleId}")
    public List<BdQuestion> getByModule(@PathVariable Long moduleId)
    {
        return service.getQuestionsForModule(moduleId);
    }

    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "moduleId", required = false) Long moduleId)
    {
        try
        {
            if (file.isEmpty())
            {
                return ResponseEntity.badRequest().build();
            }
            return ResponseEntity.ok(service.importQuestionsExcel(file, moduleId));
        }
        catch (Exception e)
        {
            System.err.println("Erreur lors de l'import Excel : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }


    @PostMapping
    public ResponseEntity<BdQuestion> create(@RequestBody BdQuestion question)
    {
        return ResponseEntity.ok(service.save(question));
    }


    @PutMapping("/{id}")
    public ResponseEntity<BdQuestion> update(@PathVariable Long id, @RequestBody BdQuestion question)
    {
        return ResponseEntity.ok(service.update(id, question));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id)
    {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/delete-bulk")
    public ResponseEntity<List<String>> deleteBulk(@RequestBody List<Long> ids)
    {
        List<String> result = service.deleteBulk(ids);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<BdQuestion> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(service.toggleStatus(id));
    }

    // Bulk activate
    @PutMapping("/activate")
    public ResponseEntity<Void> activateBulk(@RequestBody List<Long> ids)
    {
        service.activateBulk(ids);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/deactivate")
    public ResponseEntity<Void> deactivateBulk(@RequestBody List<Long> ids)
    {
        service.deactivateBulk(ids);
        return ResponseEntity.ok().build();
    }
}
