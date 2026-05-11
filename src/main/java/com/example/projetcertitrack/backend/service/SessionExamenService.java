package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Etablissement;
import com.example.projetcertitrack.backend.entity.EtatSessionExamen;
import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.EtablissementRepository;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.ScoreGMetrixRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.example.projetcertitrack.backend.entity.Module;

@Service
@RequiredArgsConstructor
public class SessionExamenService {

    private final SessionExamenRepository sessionRepo;
    private final ScoreGMetrixRepository scoreRepo;
    private final EtablissementRepository etablissementRepo;
    private final ModuleRepository moduleRepo;



    /*private void mettreAJourEtat(SessionExamen session) {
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
    }*/

    public void mettreAJourEtat(SessionExamen session) {
        if (session.getEtat() == EtatSessionExamen.CLOTUREE) return;

        LocalDateTime maintenant = LocalDateTime.now();

        // Calcul du délai de fermeture
        int heures = (session.getHeuresAvantFermeture() != null) ? session.getHeuresAvantFermeture() : 0;
        LocalDateTime limiteReservation = session.getDateHeureExamen().minusHours(heures);

        // 1. Vérification du temps
        boolean tempsDepasse = maintenant.isAfter(limiteReservation);

        // 2. Vérification de la capacité
        boolean estPlein = session.getNbReservations() >= session.getCapacite();

        if (tempsDepasse || estPlein) {
            session.setEtat(EtatSessionExamen.CLOTUREE);
        } else {
            session.setEtat(EtatSessionExamen.EN_COURS);
        }
    }


    /*@Transactional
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
    }*/


    @Transactional
    public SessionExamen updateSession(Long id, SessionExamen updatedData) {
        SessionExamen existing = sessionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session introuvable"));

        // On ne peut modifier qu'une session qui n'est pas encore clôturée
        if (existing.getEtat() == EtatSessionExamen.CLOTUREE) {
            throw new RuntimeException("Modification refusée : La session est déjà clôturée.");
        }

        // Vérification si le nouveau module est actif (si le module a changé)
        if (updatedData.getModule() != null) {
            Module module = moduleRepo.findById(updatedData.getModule().getIdModule())
                    .orElseThrow(() -> new RuntimeException("Module introuvable"));
            if (!module.isDisponibilite()) {
                throw new RuntimeException("Le module sélectionné n'est pas actif.");
            }
            existing.setModule(module);
        }

        // Mise à jour des champs simples
        existing.setNomExamen(updatedData.getNomExamen());
        existing.setDateHeureExamen(updatedData.getDateHeureExamen());
        existing.setHeuresAvantFermeture(updatedData.getHeuresAvantFermeture());
        existing.setCapacite(updatedData.getCapacite());
        existing.setCentreExamen(updatedData.getCentreExamen());
        existing.setLangue(updatedData.getLangue());
        existing.setCodeAcces(updatedData.getCodeAcces());

        mettreAJourEtat(existing);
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



   /* public Optional<SessionExamen> getById(Long id) {
        return sessionRepo.findById(id);
    }*/



   /* public List<ModuleTenant> getModulesLastImport(Long etabId) {
        // 1. On prépare le deuxième argument
        LocalDateTime ilYa24Heures = LocalDateTime.now().minusHours(24);

        // 2. On passe les DEUX arguments au repository
        return scoreRepo.findModulesImportedSince(etabId, ilYa24Heures);
    }*/



    /*@Transactional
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
    }*/

    @Transactional
    public SessionExamen createSession(SessionExamen newSession, Long etabId) {
        // 1. Vérifier l'établissement
        Etablissement etab = etablissementRepo.findById(etabId)
                .orElseThrow(() -> new RuntimeException("Etablissement non trouvé"));

        // 2. Vérifier si le module existe et est ACTIF
        Module module = moduleRepo.findById(newSession.getModule().getIdModule())
                .orElseThrow(() -> new RuntimeException("Module introuvable"));

        if (!module.isDisponibilite()) { // "disponibilite" est votre champ boolean dans l'entité Module
            throw new RuntimeException("Impossible de créer une session : le module " + module.getNom() + " n'est pas actif.");
        }

        newSession.setEtablissement(etab);
        newSession.setModule(module);

        // On ne vérifie plus si le module est utilisé ailleurs (Autorise plusieurs sessions)

        mettreAJourEtat(newSession);
        return sessionRepo.save(newSession);
    }

    /*public List<SessionExamen> getSessionsByEtablissements(List<Long> ids) {
        List<SessionExamen> sessions = sessionRepo.findByEtablissement_IdEtabIn(ids);

        sessions.forEach(this::mettreAJourEtat);
        //return sessionRepo.findByEtablissement_IdEtabIn(ids);
        return sessions;
    }*/

    public List<SessionExamen> getSessionsByEtablissements(List<Long> ids) {
        List<SessionExamen> sessions = sessionRepo.findByEtablissement_IdEtabIn(ids);
        // On actualise l'état (ouvert/fermé) en temps réel selon le temps et les réservations
        sessions.forEach(this::mettreAJourEtat);
        return sessions;
    }
}
