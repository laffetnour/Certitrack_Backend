package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.SessionInscDTO;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionInscription;
import com.example.projetcertitrack.backend.entity.SessionTest;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SessionInscriptionRepository;
import com.example.projetcertitrack.backend.repository.SessionTestRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service

public class SessionInscService {

    @Autowired
    private SessionInscriptionRepository sessionInscRepo;

    @Autowired
    private SessionTestRepository sessionTestRepo;

    @Autowired
    private ModuleTenantRepository moduleTenantRepo;



    public SessionInscription saveSessionInsc(SessionInscDTO dto) {
        // 1. Déterminer l'ID actuel pour exclure soi-même des collisions
        Long currentId = (dto.getId() != null) ? dto.getId() : -1L;

        // 2. Vérifier les collisions avec d'autres sessions d'inscription
        List<SessionInscription> collisions = sessionInscRepo.findCollidingSessionsExcludingSelf(
                dto.getModuleTenantId(),
                dto.getDateDebutInsc(),
                currentId
        );

        if (!collisions.isEmpty()) {
            LocalDateTime finExistante = collisions.get(0).getDateFinInsc();
            throw new RuntimeException("Il y a déjà une autre session encore ouverte dans ce module (se termine le " +
                    finExistante.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
        }

        // 3. Préparer l'objet (en gardant l'ID si c'est un update)
        SessionInscription si = new SessionInscription();
        if (dto.getId() != null) {
            si.setId(dto.getId()); // CRUCIAL pour que l'update fonctionne
        }
        si.setNomSession(dto.getNomSession());
        si.setDateDebutInsc(dto.getDateDebutInsc());
        si.setDateFinInsc(dto.getDateFinInsc());

        ModuleTenant mt = new ModuleTenant();
        mt.setId(dto.getModuleTenantId());
        si.setModuleTenant(mt);

        // 4. Vérifier la cohérence avec la session de TEST
        List<SessionTest> tests = sessionTestRepo.findByModuleTenantId(dto.getModuleTenantId());
        if (!tests.isEmpty()) {
            SessionTest testAssocie = tests.get(0);

            // Conversion sécurisée
            LocalDate dateDuTest = new java.sql.Date(testAssocie.getDateDebut().getTime()).toLocalDate();
            LocalDate dateFinInscription = si.getDateFinInsc().toLocalDate();

            System.out.println("DEBUG : Fin Insc [" + dateFinInscription + "] VS Jour Test [" + dateDuTest + "]");

            // Règle : Fin inscription doit être STRICTEMENT AVANT le jour du test
            if (!dateFinInscription.isBefore(dateDuTest)) {
                throw new RuntimeException("Erreur : L'inscription doit finir au moins un jour AVANT le test (Test le " + dateDuTest + ")");
            }
        }

        // 5. Sauvegarder
        return sessionInscRepo.save(si);
    }

    /*public SessionInscription updateSessionInsc(Long id, SessionInscDTO dto) {

        SessionInscription existing = sessionInscRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable avec l'id : " + id));
        existing.setNomSession(dto.getNomSession());
        existing.setDateDebutInsc(dto.getDateDebutInsc());
        existing.setDateFinInsc(dto.getDateFinInsc());


        ModuleTenant mt = new ModuleTenant();
        mt.setId(dto.getModuleTenantId());
        existing.setModuleTenant(mt);


        List<SessionTest> tests = sessionTestRepo.findByModuleTenantId(dto.getModuleTenantId());
        if (!tests.isEmpty()) {
            SessionTest testAssocie = tests.get(0);
            LocalDateTime dateDebutTest = testAssocie.getDateDebut().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            if (existing.getDateFinInsc().isAfter(dateDebutTest)) {
                throw new RuntimeException("Erreur : La fin d'inscription dépasse le début du test !");
            }
        }
        return sessionInscRepo.save(existing);
    }*/


    public SessionInscription updateSessionInsc(Long id, SessionInscDTO dto) {
        // 1. Récupérer la session existante
        SessionInscription existing = sessionInscRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable avec l'id : " + id));

        // 2. VÉRIFICATION DES COLLISIONS (Exclure la session actuelle par son ID)
        // On vérifie si une AUTRE session bloque l'update de celle-ci
        List<SessionInscription> collisions = sessionInscRepo.findCollidingSessionsExcludingSelf(
                dto.getModuleTenantId(),
                dto.getDateDebutInsc(),
                id // On passe l'ID de la session en cours de modification
        );

        if (!collisions.isEmpty()) {
            LocalDateTime finExistante = collisions.get(0).getDateFinInsc();
            throw new RuntimeException("Collision : Une autre session dans ce module se termine le " +
                    finExistante.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }

        // 3. Mise à jour des données de l'objet existant
        existing.setNomSession(dto.getNomSession());
        existing.setDateDebutInsc(dto.getDateDebutInsc());
        existing.setDateFinInsc(dto.getDateFinInsc());

        ModuleTenant mt = new ModuleTenant();
        mt.setId(dto.getModuleTenantId());
        existing.setModuleTenant(mt);

        // 4. VÉRIFICATION PAR RAPPORT AU TEST (Règle du même jour)
        List<SessionTest> tests = sessionTestRepo.findByModuleTenantId(dto.getModuleTenantId());
        if (!tests.isEmpty()) {
            SessionTest testAssocie = tests.get(0);

            // Conversion sécurisée (évite le UnsupportedOperationException)
            LocalDate dateDuTest = new java.sql.Date(testAssocie.getDateDebut().getTime()).toLocalDate();
            LocalDate dateFinInsc = existing.getDateFinInsc().toLocalDate();

            // Règle : Erreur si la fin d'inscription n'est pas STRICTEMENT AVANT le test
            if (!dateFinInsc.isBefore(dateDuTest)) {
                throw new RuntimeException("Erreur : L'inscription doit finir au moins un jour AVANT le test. (Test prévu le " + dateDuTest + ")");
            }
        }

        return sessionInscRepo.save(existing);
    }

    @Transactional(readOnly = true)
    public List<SessionInscription> getSessionsByTenant(Long tenantId) {
        if (tenantId == null) {
            return List.of();
        }

        List<SessionInscription> sessions = sessionInscRepo.findByTenantId(tenantId);

        // Log pour le debug (Optionnel)
        System.out.println("Sessions trouvées pour le tenant " + tenantId + " : " + sessions.size());

        return sessions;
    }
}