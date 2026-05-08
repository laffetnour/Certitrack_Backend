package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.ScoreGMetrixRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionExamenService {

    private final SessionExamenRepository sessionRepo;
    private final ScoreGMetrixRepository scoreRepo;
    private final EtablissementRepository etablissementRepo;


    private void mettreAJourEtat(SessionExamen session) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debut = session.getDateDebutReservation();
        LocalDateTime fin = session.getDateFinReservation();

        if (debut == null || fin == null) return;

        if (maintenant.isBefore(debut)) {
            session.setEtat(EtatSessionExamen.PLANIFIEE);
        } else if (maintenant.isAfter(debut) && maintenant.isBefore(fin)) {
            session.setEtat(EtatSessionExamen.EN_COURS);
        } else if (maintenant.isAfter(fin)) {
            session.setEtat(EtatSessionExamen.CLOTUREE);
        }
    }

    /*@Transactional
    public SessionExamen createSession(SessionExamen newSession) {
        mettreAJourEtat(newSession);

        for (ModuleTenant mt : newSession.getModulesAutorises()) {
            boolean dejaOuvert = sessionRepo.existsByModulesAutorises_IdAndEtatIn(
                    mt.getId(),
                    List.of(EtatSessionExamen.PLANIFIEE, EtatSessionExamen.EN_COURS)
            );

            if (dejaOuvert) {
                String nomModule = "ID: " + mt.getId();
                if (mt.getModule() != null) {
                    nomModule = mt.getModule().getNom();
                }

                throw new RuntimeException("Le module " + nomModule + " est déjà rattaché à une session active.");
            }
        }
        return sessionRepo.save(newSession);
    }*/


    /*@Transactional
    public SessionExamen updateSession(Long id, SessionExamen updatedData) {
        SessionExamen existing = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session d'examen introuvable avec l'ID : " + id));

        mettreAJourEtat(updatedData);

        if (existing.getEtat() != EtatSessionExamen.PLANIFIEE) {
            throw new RuntimeException("Modification refusée : La session est déjà " + existing.getEtat() +
                    ". On ne peut modifier qu'une session PLANIFIEE.");
        }

        List<Long> newModuleIds = updatedData.getModulesAutorises().stream()
                .map(ModuleTenant::getId)
                .collect(Collectors.toList());

        if (!newModuleIds.isEmpty()) {
            boolean estDejaReserveAilleurs = sessionRepo.existsByModulesInOtherActiveSessions(
                    newModuleIds,
                    id,
                    List.of(EtatSessionExamen.PLANIFIEE, EtatSessionExamen.EN_COURS)
            );

            if (estDejaReserveAilleurs) {
                throw new RuntimeException("Modification impossible : l'un des modules sélectionnés est déjà programmé dans une autre session active.");
            }
        }

        existing.setNomExamen(updatedData.getNomExamen());
        existing.setDateHeureExamen(updatedData.getDateHeureExamen());
        existing.setDateDebutReservation(updatedData.getDateDebutReservation());
        existing.setDateFinReservation(updatedData.getDateFinReservation());
        existing.setCapacite(updatedData.getCapacite());
        existing.setEtat(updatedData.getEtat());
        existing.setCentreExamen(updatedData.getCentreExamen());
        existing.setLangue(updatedData.getLangue());
        existing.setCodeAcces(updatedData.getCodeAcces());
        existing.getModulesAutorises().clear();
        existing.getModulesAutorises().addAll(updatedData.getModulesAutorises());

        return sessionRepo.save(existing);
    }*/

    @Transactional
    public SessionExamen updateSession(Long id, SessionExamen updatedData) {
        SessionExamen existing = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        mettreAJourEtat(updatedData);

        if (existing.getEtat() != EtatSessionExamen.PLANIFIEE) {
            throw new RuntimeException("La session est déjà \" + existing.getEtat() +\n" +
                    "                    \". On ne peut modifier qu'une session PLANIFIEE.");
        }

        // Vérification de doublon pour le nouveau module
        if (updatedData.getModuleAutorise() != null) {
            boolean estDejaReserveAilleurs = sessionRepo.existsByModuleInOtherActiveSessions(
                    updatedData.getModuleAutorise().getId(),
                    existing.getEtablissement().getIdEtab(),
                    id,
                    List.of(EtatSessionExamen.PLANIFIEE, EtatSessionExamen.EN_COURS)
            );

            if (estDejaReserveAilleurs) {
                throw new RuntimeException("Modification impossible : l'un des modules sélectionnés est déjà programmé dans une autre session active.");
            }
        }

        // Mise à jour des champs
        existing.setNomExamen(updatedData.getNomExamen());
        existing.setDateHeureExamen(updatedData.getDateHeureExamen());
        existing.setDateDebutReservation(updatedData.getDateDebutReservation());
        existing.setDateFinReservation(updatedData.getDateFinReservation());
        existing.setCapacite(updatedData.getCapacite());
        //existing.setEtat(updatedData.getEtat());
        existing.setCentreExamen(updatedData.getCentreExamen());
        existing.setLangue(updatedData.getLangue());
        existing.setCodeAcces(updatedData.getCodeAcces());

        // On remplace l'ancien module par le nouveau
        existing.setModuleAutorise(updatedData.getModuleAutorise());

        return sessionRepo.save(existing);
    }


    @Transactional
    public void deleteSession(Long id) {
        SessionExamen session = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        if (session.getReservations() != null && !session.getReservations().isEmpty()) {
            throw new RuntimeException("Suppression impossible : des candidats ont déjà réservé pour cette session.");
        }

        sessionRepo.delete(session);
    }

   /* public List<SessionExamen> getAllSessions() {
        List<SessionExamen> sessions = sessionRepo.findAll();
        sessions.forEach(this::mettreAJourEtat);
        return sessions;
    }*/

    public Optional<SessionExamen> getById(Long id) {
        return sessionRepo.findById(id);
    }

    /*public List<ModuleTenant> getModulesLastImport() {
        return scoreRepo.findModulesFromLastImport();
    }*/

    public List<ModuleTenant> getModulesLastImport(Long etabId) {
        // 1. On prépare le deuxième argument
        LocalDateTime ilYa24Heures = LocalDateTime.now().minusHours(24);

        // 2. On passe les DEUX arguments au repository
        return scoreRepo.findModulesImportedSince(etabId, ilYa24Heures);
    }


    /*@Transactional
    public SessionExamen createSession(SessionExamen newSession, Long etabId) {
        Etablissement etab = etablissementRepo.findById(etabId)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        newSession.setEtablissement(etab);
        mettreAJourEtat(newSession);

        // Vérification des doublons limitée à cet établissement spécifique
        for (ModuleTenant mt : newSession.getModulesAutorises()) {
            boolean dejaOuvert = sessionRepo.existsByModulesInOtherActiveSessions(
                    List.of(mt.getId()), etabId, -1L,
                    List.of(EtatSessionExamen.PLANIFIEE, EtatSessionExamen.EN_COURS)
            );
            if (dejaOuvert) throw new RuntimeException("Module déjà actif dans cet établissement.");
        }
        return sessionRepo.save(newSession);
    }*/
    @Transactional
    public SessionExamen createSession(SessionExamen newSession, Long etabId) {
        Etablissement etab = etablissementRepo.findById(etabId)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        newSession.setEtablissement(etab);
        mettreAJourEtat(newSession);

        // Vérification pour l'unique module sélectionné
        if (newSession.getModuleAutorise() != null) {
            boolean dejaOuvert = sessionRepo.existsByModuleInOtherActiveSessions(
                    newSession.getModuleAutorise().getId(),
                    etabId,
                    -1L,
                    List.of(EtatSessionExamen.PLANIFIEE, EtatSessionExamen.EN_COURS)
            );
            if (dejaOuvert) throw new RuntimeException("Ce module est déjà actif dans une autre session de cet établissement.");
        }

        return sessionRepo.save(newSession);
    }

    public List<SessionExamen> getSessionsByEtablissements(List<Long> ids) {
        List<SessionExamen> sessions = sessionRepo.findByEtablissement_IdEtabIn(ids);

        sessions.forEach(this::mettreAJourEtat);
        //return sessionRepo.findByEtablissement_IdEtabIn(ids);
        return sessions;
    }
}
