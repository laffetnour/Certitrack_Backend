package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.EpreuveSimpleDTO;
import com.example.projetcertitrack.backend.entity.Epreuve;
import com.example.projetcertitrack.backend.repository.EpreuveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class EpreuveController {

    private final EpreuveRepository epreuveRepository;

    @GetMapping("/candidat/epreuves/{idCandidat}")
    public List<EpreuveSimpleDTO> getEpreuvesByCandidat(@PathVariable Long idCandidat) {
        return epreuveRepository.findByCandidat_IdUtilisateur(idCandidat)
                .stream()
                .map(e -> {
                    EpreuveSimpleDTO dto = new EpreuveSimpleDTO();
                    dto.idEpreuve = e.getIdEpreuve();
                    dto.dhEpreuve = e.getDhEpreuve();
                    dto.score = e.getScore();
                    dto.duree = e.getDuree();
                    dto.status = e.getStatus();
                    dto.sessionId = e.getSession().getId();
                    if (e.getModuleTenant() != null) {
                        dto.moduleTenantId = e.getModuleTenant().getId();
                    }
                    return dto;
                })
                .toList();
    }
}
