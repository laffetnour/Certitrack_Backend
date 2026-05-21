package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.ReservationDisplayDTO;
import com.example.projetcertitrack.backend.dto.ReservationRequest;
import com.example.projetcertitrack.backend.service.ReservationExamenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ReservationExamenController
{
    private final ReservationExamenService service;

    @PostMapping
    public ResponseEntity<?> reserver(@RequestBody ReservationRequest request)
    {
        service.reserver(
                request.getInscriptionId(),
                request.getSessionExamenId(),
                request.getUsernameCertiport()
        );
        return ResponseEntity.ok(Map.of("message", "Réservation confirmée"));
    }

    @GetMapping("/{etabId}")
    public List<ReservationDisplayDTO> getList(
            @PathVariable Long etabId,
            @RequestParam(required = false) Long sessionId)
    {
        return service.getReservations(etabId, sessionId);
    }
}
