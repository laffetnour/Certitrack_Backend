package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.Session;
import com.example.projetcertitrack.backend.service.SessionInscService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SessionInscController {

    private final SessionInscService service;

    @GetMapping("/modules/{userId}")
    public List<ModuleTenant> getModules(@PathVariable Long userId) {
        return service.getModules(userId);
    }

    @GetMapping("/my/{userId}")
    public List<Session> getMy(@PathVariable Long userId) {
        return service.getMySessions(userId);
    }

    @GetMapping("/module/{id}")
    public List<Session> getByModule(@PathVariable Long id) {
        return service.getByModule(id);
    }

    @PostMapping("/add/{moduleId}/{userId}")
    public Session add(@PathVariable Long moduleId,
                       @PathVariable Long userId,
                       @RequestBody Session s) {
        return service.addSession(moduleId, s, userId);
    }

    @PutMapping("/update/{id}/{userId}")
    public Session update(@PathVariable Long id,
                          @PathVariable Long userId,
                          @RequestBody Session s) {
        return service.updateSession(id, s, userId);
    }

    @DeleteMapping("/{id}/{userId}")
    public void delete(@PathVariable Long id,
                       @PathVariable Long userId) {
        service.deleteSession(id, userId);
    }
}