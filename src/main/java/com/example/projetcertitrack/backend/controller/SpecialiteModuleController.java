package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.AffectationRequest;
import com.example.projetcertitrack.backend.entity.SpecialiteModule;
import com.example.projetcertitrack.backend.repository.SpecialiteModuleRepository;
import com.example.projetcertitrack.backend.service.SpecialiteModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/specialite-modules")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SpecialiteModuleController
{

    private final SpecialiteModuleService specialiteModuleService;
    private final SpecialiteModuleRepository specialiteModuleRepository;

    @PostMapping("/affecter")
    public ResponseEntity<?> affecterModules(@RequestBody AffectationRequest request)
    {
        try
        {
            specialiteModuleService.affecterModules(
                    request.getSpecialiteIds(),
                    request.getModuleTenantIds(),
                    request.getModeAffichage(),
                    request.getAjoutePar()
            );

            return ResponseEntity.ok(Map.of("message", "Affectation réussie avec succès !"));
        }
        catch (Exception e)
        {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/specialite/{id}")
    public ResponseEntity<?> getModulesBySpecialite(@PathVariable Long id)
    {
        return ResponseEntity.ok(specialiteModuleService.getModulesBySpec(id));
    }

    @PutMapping("/specialite/{specId}/mode")
    public ResponseEntity<Void> updateMode(@PathVariable Long specId, @RequestParam String mode)
    {
        specialiteModuleService.changerModeSpecialite(specId, mode);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{idLiaison}")
    public ResponseEntity<Void> delete(@PathVariable Long idLiaison)
    {
        specialiteModuleService.retirerModuleDeSpecialite(idLiaison);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/all")
    public List<SpecialiteModule> getAll()
    {
        return specialiteModuleRepository.findAll();
    }

    @GetMapping("/etablissement/{idEtab}")
    public List<SpecialiteModule> getByEtablissement(@PathVariable Long idEtab)
    {
        return specialiteModuleService.getModulesByEtab(idEtab);
    }
}
