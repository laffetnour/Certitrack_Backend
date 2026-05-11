package com.example.projetcertitrack.backend.controller;

import com.example.projetcertitrack.backend.dto.*;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import com.example.projetcertitrack.backend.service.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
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
    private final AdminService adminService;
    private final DirecteurService directeurService;
    private final EtablissementRepository etablissementRepository;


    private Utilisateur getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
    }
    private Long resolveEtabId(Long paramEtabId) {
        Utilisateur currentUser = getCurrentAuthenticatedUser();
        boolean isAdminTenant = currentUser.getRole().equals(Role.adminTenant);
        boolean isDirecteur = currentUser.getRole().equals(Role.directeurEtab);

        boolean isSuperAdmin = currentUser.getRole().equals(Role.superAdmin);

        if (paramEtabId != null) {
            if (isSuperAdmin) {

                return paramEtabId;
            }
            if (isAdminTenant) {
                boolean belongsToTenant = etablissementRepository.existsByIdEtabAndTenant_IdTenant(
                        paramEtabId,
                        currentUser.getTenant().getIdTenant()
                );

                if (!belongsToTenant) {
                    throw new AccessDeniedException("Sécurité : Cet établissement ne fait pas partie de votre organisation.");
                }
                return paramEtabId;
            }

            if (isDirecteur) {

                return directeurService.getCurrentEtablissement().getIdEtab();
            }
        }

        return directeurService.getCurrentEtablissement().getIdEtab();
    }

    /*private Etablissement getEtablissementAdmin() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Utilisateur admin = userRepository.findByEmailProfessionnel(email)
                .orElseThrow(() -> new RuntimeException("Admin non trouvé"));

        if (admin.getEtablissements() == null || admin.getEtablissements().isEmpty()) {
            throw new RuntimeException("Aucun établissement associé à cet admin");
        }

        return admin.getEtablissements().get(0);
    }*/


    @GetMapping("/candidats")
    public ResponseEntity<List<UserReponse>> getCandidats(@RequestParam(required = false) Long etabId) {

        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);

        List<Utilisateur> candidats = userRepository
                .findByRoleAndEtablissement_IdEtab(Role.Candidat, idToUse);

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

    @PostMapping("/candidats")
    public ResponseEntity<UserReponse> createCandidat(@RequestBody CreateUserRequest request, @RequestParam(required = false) Long etabId) {
        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement non trouvé avec l'ID : " + idToUse));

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
        //candidat.setEtablissements(List.of(etab));
        candidat.setEtablissement(etab);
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


    private UserReponse mapToDTO(Utilisateur user) {
        UserReponse dto = new UserReponse();
        dto.setId(user.getIdUtilisateur());
        dto.setNom(user.getNom());
        dto.setPrenom(user.getPrenom());
        dto.setUsername(user.getEmailProfessionnel());
        dto.setStatut(user.isStatut());
        dto.setDateNais(user.getDateNais());

        if (user instanceof Candidat) {
            Candidat candidat = (Candidat) user;
            dto.setIdentifiantSpecifique(candidat.getIdentifiantSpecifique());

            if (candidat.getSpecialite() != null) {
                dto.setSpecialite(candidat.getSpecialite());
            }
        }

        /*if (user.getSpecialite() != null) {
            dto.setSpecialite(user.getSpecialite());
        }

        if (user.getEtablissements() != null && !user.getEtablissements().isEmpty()) {
            dto.setNomEtablissement(user.getEtablissements().get(0).getNom());
        }*/

        if (user.getEtablissement() != null) {
            dto.setNomEtablissement(user.getEtablissement().getNom());
        }

        return dto;
    }

    @GetMapping("/candidats/by-specialite")
    public ResponseEntity<?> getCandidatsBySpecialite(@RequestParam(required = false) Long etabId) {
        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);

        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable avec l'ID : " + idToUse));

        List<Specialite> specialites = etab.getSpecialites();


        Map<String, List<UserReponse>> result = new HashMap<>();

        /* for (Specialite sp : specialites) {
            List<Utilisateur> candidats = userRepository
                    .findByRoleAndSpecialite_IdSpecialiteAndEtablissement_IdEtab(
                            Role.Candidat,
                            sp.getIdSpecialite(),
                            etab.getIdEtab()
                    );*/

        for (Specialite sp : specialites) {

            List<Candidat> candidats = candidatRepository
                    .findBySpecialite_IdSpecialiteAndEtablissement_IdEtab(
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
    public ResponseEntity<List<Specialite>> getSpecialites(@RequestParam(required = false) Long etabId) {
        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable avec l'ID : " + idToUse));

        List<Specialite> specialites = etab.getSpecialites();
        return ResponseEntity.ok(specialites);
    }


    @GetMapping("/candidats/count/{idEtab}")
    public ResponseEntity<Long> getCandidatCount(@PathVariable Long idEtab) {
        long count = userRepository.findByRoleAndEtablissement_IdEtab(Role.Candidat, idEtab).size();
        return ResponseEntity.ok(count);
    }


    @GetMapping("/sessions/cloturees")
    public ResponseEntity<?> getSessionsCloturees(@RequestParam(required = false) Long etabId) {

        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

        List<Session> sessions = sessionRepository
                .findByEtatAndModuleTenant_Tenant_IdTenant(
                        EtatSession.cloturee,
                        etab.getTenant().getIdTenant()
                );

        return ResponseEntity.ok(sessions);
    }


    @GetMapping("/resultats")
    public ResponseEntity<?> getResultats(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin,
            @RequestParam(required = false) Long etabId
    ) {
        //Etablissement etab = getEtablissementAdmin();

        Long idToUse = resolveEtabId(etabId);
        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

        Long sId = (sessionId != null && !sessionId.equals("null") && !sessionId.isEmpty())
                ? Long.valueOf(sessionId)
                : null;

        LocalDateTime d1 = null;
        if (dateDebut != null && dateDebut.length() == 10) {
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
                idToUse
        );

        return ResponseEntity.ok(result);
    }


    @GetMapping("/resultats/export")
    public ResponseEntity<ByteArrayResource> exportResultats(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin,
            @RequestParam(required = false) Long etabId
    ) {

        //Etablissement etab = getEtablissementAdmin();
        Long idToUse = resolveEtabId(etabId);

        Etablissement etab = etablissementRepository.findById(idToUse)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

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
                idToUse
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=resultats.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }

    @GetMapping("/stats/modules/{idEtab}")
    public ResponseEntity<List<StatDTO>> getStatsModules(@PathVariable Long idEtab) {
        return ResponseEntity.ok(adminService.getStatsModules(idEtab));
    }

    @GetMapping("/stats/specialites/{idEtab}")
    public ResponseEntity<List<StatDTO>> getStatsSpecialites(@PathVariable Long idEtab) {
        return ResponseEntity.ok(adminService.getStatsSpecialites(idEtab));
    }

}