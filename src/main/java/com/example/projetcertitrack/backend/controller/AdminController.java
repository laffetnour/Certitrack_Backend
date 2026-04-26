package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.CreateUserRequest;
import com.example.projetcertitrack.backend.dto.ResultatSessionDTO;
import com.example.projetcertitrack.backend.dto.UpdateUserRequest;
import com.example.projetcertitrack.backend.dto.UserReponse;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.CandidatRepository;
import com.example.projetcertitrack.backend.repository.SessionRepository;
import com.example.projetcertitrack.backend.repository.SpecialiteRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import com.example.projetcertitrack.backend.service.CandidatService;
import com.example.projetcertitrack.backend.service.EmailService;
import com.example.projetcertitrack.backend.service.ResultatService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private final UserRepository userRepository;
    private final CandidatService candidatService;
    private final PasswordEncoder passwordEncoder;
    private final SpecialiteRepository specialiteRepository;
    private final EmailService emailService;
    private final CandidatRepository candidatRepository;
    private final SessionRepository sessionRepository;
    private final ResultatService resultatService;


    private Etablissement getEtablissementAdmin() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (admin.getEtablissements() == null || admin.getEtablissements().isEmpty()) {
            throw new RuntimeException("Aucun établissement associé à cet admin");
        }

        return admin.getEtablissements().get(0);
    }


    @GetMapping("/candidats")
    public ResponseEntity<List<UserReponse>> getCandidats() {

        Etablissement etab = getEtablissementAdmin();

        List<Utilisateur> candidats = userRepository
                .findByRoleAndEtablissements_IdEtab(Role.Candidat, etab.getIdEtab());

        List<UserReponse> dtos = candidats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }


    @GetMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> getCandidatById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(this::mapToDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }




    /*@PostMapping("/candidats")
    public ResponseEntity<UserReponse> createCandidat(@RequestBody CreateUserRequest request) {
        Etablissement etab = getEtablissementAdmin();


        Specialite specialite = specialiteRepository
                .findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));



        Utilisateur user = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .emailProfessionnel(request.getUsername())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                //.nomEtablissement(nomEtab)
                .dateNais(request.getDateNais())
                .role(Role.Candidat)
                .statut(true)
                .specialite(specialite)
                .etablissements(List.of(etab))
                .tenant(etab.getTenant())
                .build();

        Utilisateur savedUser = userRepository.save(user);
        return ResponseEntity.ok(mapToDTO(savedUser));
    }*/



    @PostMapping("/candidats")
    public ResponseEntity<UserReponse> createCandidat(@RequestBody CreateUserRequest request) {
        Etablissement etab = getEtablissementAdmin();

        Specialite specialite = specialiteRepository
                .findById(request.getSpecialiteId())
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));

        Candidat candidat = new Candidat();


        candidat.setNom(request.getNom());
        candidat.setPrenom(request.getPrenom());
        candidat.setEmailProfessionnel(request.getUsername());
        candidat.setMotDePasse(passwordEncoder.encode(request.getPassword()));
        candidat.setDateNais(request.getDateNais());
        candidat.setRole(Role.Candidat);
        candidat.setStatut(true);
        candidat.setSpecialite(specialite);
        candidat.setEtablissements(List.of(etab));
        candidat.setTenant(etab.getTenant());
        candidat.setIdentifiantSpecifique(request.getIdentifiantSpecifique());
        candidat.setNbreEpreuve(0);

        Candidat savedCandidat = candidatRepository.save(candidat);

        return ResponseEntity.ok(mapToDTO(savedCandidat));
    }




    @PutMapping("/candidats/{id}")
    public ResponseEntity<UserReponse> updateCandidat(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return candidatRepository.findById(id) // Utilisez candidatRepository pour accéder au champ spécifique
                .map(candidat -> {
                    candidat.setNom(request.getNom());
                    candidat.setPrenom(request.getPrenom());
                    candidat.setEmailProfessionnel(request.getUsername());
                    candidat.setDateNais(request.getDateNais());
                    candidat.setIdentifiantSpecifique(request.getIdentifiantSpecifique());
                    candidat.setNbreEpreuve(request.getNbreEpreuve());
                    candidat.setStatut(true);

                    if (request.getSpecialiteId() != null) {
                        Specialite spec = specialiteRepository.findById(request.getSpecialiteId())
                                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));
                        candidat.setSpecialite(spec);
                    }
                    Candidat updated = candidatRepository.save(candidat);
                    return ResponseEntity.ok(mapToDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping("/candidats/{id}/status")
    public ResponseEntity<UserReponse> toggleStatus(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setStatut(!user.isStatut());
                    Utilisateur updatedUser = userRepository.save(user);

                    emailService.sendStatusUpdateEmail(
                            updatedUser.getEmailProfessionnel(),
                            updatedUser.getNom(),
                            updatedUser.getPrenom(),
                            updatedUser.isStatut()
                    );

                    return ResponseEntity.ok(mapToDTO(updatedUser));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping("/candidats/activate-multiple")
    public ResponseEntity<String> activateMultiple(@RequestBody List<Long> ids) {
        List<Utilisateur> users = userRepository.findAllById(ids);
        users.forEach(user -> {
            user.setStatut(true);
            emailService.sendStatusUpdateEmail(user.getEmailProfessionnel(), user.getNom(), user.getPrenom(), true);
        });

        userRepository.saveAll(users);
        return ResponseEntity.ok(users.size() + " candidats activés");
    }


    @PutMapping("/candidats/deactivate-multiple")
    public ResponseEntity<String> deactivateMultiple(@RequestBody List<Long> ids) {
        List<Utilisateur> users = userRepository.findAllById(ids);
        users.forEach(user ->{ user.setStatut(false);
            emailService.sendStatusUpdateEmail(user.getEmailProfessionnel(), user.getNom(), user.getPrenom(), false);

        });
        userRepository.saveAll(users);
        return ResponseEntity.ok(users.size() + " candidats désactivés");
    }

    @DeleteMapping("/candidats/{id}")
    public ResponseEntity<?> deleteCandidat(@PathVariable Long id) {
        try {
            if (userRepository.existsById(id)) {
                userRepository.deleteById(id);
                return ResponseEntity.ok().build();
            }
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException e) {
            // ICI : On force le retour 409
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Contrainte d'intégrité : relations existantes.");
        }
    }

    /*@DeleteMapping("/candidats/{id}")
    public ResponseEntity<Void> deleteCandidat(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }*/




    /*private UserReponse mapToDTO(Utilisateur user) {

        String nomEtab = (user.getEtablissements() != null && !user.getEtablissements().isEmpty())
                ? user.getEtablissements().get(0).getNom()
                : "Aucun";

        return UserReponse.builder()
                .id(user.getIdUtilisateur())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .username(user.getEmailProfessionnel())
                .nomEtablissement(nomEtab)
                .role(user.getRole())
                .statut(user.isStatut())
                .dateNais(user.getDateNais())
                .specialite(user.getSpecialite())

                .build();
    }*/


    private UserReponse mapToDTO(Utilisateur user) {
        UserReponse dto = new UserReponse();
        dto.setId(user.getIdUtilisateur());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setUsername(user.getEmailProfessionnel());
        dto.setStatut(user.isStatut());
        dto.setDateNais(user.getDateNais());

        // Vérification si l'utilisateur est un Candidat
        if (user instanceof Candidat) {
            Candidat candidat = (Candidat) user;
            dto.setIdentifiantSpecifique(candidat.getIdentifiantSpecifique());
        }

        if (user.getSpecialite() != null) {
            dto.setSpecialite(user.getSpecialite());
        }

        if (user.getEtablissements() != null && !user.getEtablissements().isEmpty()) {
            dto.setNomEtablissement(user.getEtablissements().get(0).getNom());
        }

        return dto;
    }

    @GetMapping("/candidats/by-specialite")
    public ResponseEntity<?> getCandidatsBySpecialite() {
        Etablissement etab = getEtablissementAdmin();


        List<Specialite> specialites = etab.getSpecialites();


        Map<String, List<UserReponse>> result = new HashMap<>();

        for (Specialite sp : specialites) {
            List<Utilisateur> candidats = userRepository
                    .findByRoleAndSpecialite_IdSpecialiteAndEtablissements_IdEtab(
                            Role.Candidat,
                            sp.getIdSpecialite(),
                            etab.getIdEtab()
                    );
            List<UserReponse> dtos = candidats.stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());

            result.put(sp.getNom(), dtos);
        }

        return ResponseEntity.ok(result);
    }



    @GetMapping("/specialites")
    public ResponseEntity<List<Specialite>> getSpecialites() {
        Etablissement etab = getEtablissementAdmin();
        List<Specialite> specialites = etab.getSpecialites();
        return ResponseEntity.ok(specialites);
    }
    @GetMapping("/candidats/count/{idEtab}")
    public ResponseEntity<Long> getCandidatCount(@PathVariable Long idEtab) {
        long count = userRepository.findByRoleAndEtablissements_IdEtab(Role.Candidat, idEtab).size();
        return ResponseEntity.ok(count);
    }


    @GetMapping("/candidats/etablissement/{idEtab}")
    public ResponseEntity<List<Utilisateur>> getCandidatsByEtab(@PathVariable Long idEtab) {
        List<Utilisateur> candidats = userRepository.findByRoleAndEtablissements_IdEtab(Role.Candidat, idEtab);
        return ResponseEntity.ok(candidats);
    }
    @GetMapping("/sessions/cloturees")
    public ResponseEntity<?> getSessionsCloturees() {

        Etablissement etab = getEtablissementAdmin();

        List<Session> sessions = sessionRepository
                .findByEtatAndModuleTenant_Tenant_IdTenant(
                        EtatSession.cloturee,
                        etab.getTenant().getIdTenant()
                );

        return ResponseEntity.ok(sessions);
    }

    /*@GetMapping("/sessions/{sessionId}/resultats")
    public ResponseEntity<?> getResultatsSession(@PathVariable Long sessionId) {

        Etablissement etab = getEtablissementAdmin();

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        boolean avecTest = session.getModuleTenant().isAvecTest();

        List<ResultatSessionDTO> resultats = session.getInscriptions().stream()
                .map(inscription -> {

                    Utilisateur user = inscription.getCandidat();

                    // filtrer par établissement
                    if (user.getEtablissements().stream()
                            .noneMatch(e -> e.getIdEtab().equals(etab.getIdEtab()))) {
                        return null;
                    }

                    //Candidat candidat = (Candidat) user;


                    Candidat candidat = (Candidat) Hibernate.unproxy(inscription.getCandidat());

                    ResultatSessionDTO dto = ResultatSessionDTO.builder()
                            .nom(candidat.getNom())
                            .prenom(candidat.getPrenom())
                            .email(candidat.getEmailProfessionnel())
                            .dateNaissance(candidat.getDateNais())
                            .build();
                    // 🔥 AJOUT ICI
                    dto.setDateInscription(inscription.getDhCreation());

                    // calcul âge
                    if (candidat.getDateNais() != null) {
                        dto.setAge(
                                Period.between(candidat.getDateNais(), LocalDate.now()).getYears()
                        );
                    }

                    if (avecTest) {
                        Epreuve epreuve = session.getEpreuves().stream()
                                .filter(e -> e.getCandidat().getIdUtilisateur()
                                        .equals(candidat.getIdUtilisateur()))
                                .findFirst()
                                .orElse(null);

                        if (epreuve != null) {
                            dto.setScore(epreuve.getScore());
                            dto.setDuree(epreuve.getDuree());
                            dto.setStatus(epreuve.getStatus().name());
                        }
                    }

                    return dto;
                })
                .filter(Objects::nonNull)
                .toList();

        return ResponseEntity.ok(resultats);
    }
*/

   /* @GetMapping("/resultats")
    public ResponseEntity<?> getResultats(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin
    ) {

        Etablissement etab = getEtablissementAdmin();

        LocalDateTime d1 = (dateDebut != null)
                ? LocalDate.parse(dateDebut).atStartOfDay()
                : null;

        LocalDateTime d2 = (dateFin != null)
                ? LocalDate.parse(dateFin).atTime(23, 59)
                : null;

        List<ResultatSessionDTO> result =
                resultatService.getResultatsAdmin(
                        etab.getTenant().getIdTenant(),
                        sessionId,
                        d1,
                        d2,
                        etab.getIdEtab()
                );

        return ResponseEntity.ok(result);
    }*/

    @GetMapping("/resultats")
    public ResponseEntity<?> getResultats(
            @RequestParam(required = false) String sessionId, // 1. On le prend en String pour gérer le "null"
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin
    ) {
        Etablissement etab = getEtablissementAdmin();

        // Conversion sécurisée du sessionId
        Long sId = (sessionId != null && !sessionId.equals("null") && !sessionId.isEmpty())
                ? Long.valueOf(sessionId)
                : null;

        // Conversion sécurisée des dates
        LocalDateTime d1 = null;
        if (dateDebut != null && dateDebut.length() == 10) { // On vérifie la longueur yyyy-MM-dd
            d1 = LocalDate.parse(dateDebut).atStartOfDay();
        }

        LocalDateTime d2 = null;
        if (dateFin != null && dateFin.length() == 10) {
            d2 = LocalDate.parse(dateFin).atTime(23, 59, 59);
        }

        List<ResultatSessionDTO> result = resultatService.getResultatsAdmin(
                etab.getTenant().getIdTenant(),
                sId,
                d1,
                d2,
                etab.getIdEtab()
        );

        return ResponseEntity.ok(result);
    }


    @GetMapping("/resultats/export")
    public ResponseEntity<ByteArrayResource> exportResultats(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin
    ) {

        Etablissement etab = getEtablissementAdmin();

        LocalDateTime d1 = (dateDebut != null)
                ? LocalDate.parse(dateDebut).atStartOfDay()
                : null;

        LocalDateTime d2 = (dateFin != null)
                ? LocalDate.parse(dateFin).atTime(23, 59)
                : null;

        ByteArrayResource file = resultatService.exportResultatsExcel(
                etab.getTenant().getIdTenant(),
                sessionId,
                d1,
                d2,
                etab.getIdEtab()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=resultats.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }
}