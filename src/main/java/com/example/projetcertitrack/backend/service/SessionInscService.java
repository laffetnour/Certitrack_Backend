package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.SessionInscDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionInscService {

    private final SessionRepository sessionRepository;
    private final ModuleTenantRepository moduleTenantRepository;
    private final UserRepository userRepository;

    private Long resolveTenantId(Long id) {
        Optional<Utilisateur> user = userRepository.findById(id);
        if (user.isPresent() && user.get().getTenant() != null) {
            return user.get().getTenant().getIdTenant();
        }
        return id;
    }

    public List<Session> getMySessions(Long targetId) {

        Long tenantId = resolveTenantId(targetId);

        List<Session> sessions = sessionRepository.findByTenantId(tenantId);

        Date today = new Date();



        /*for (Session s : sessions) {

            if (today.before(s.getDateDebut())) {
                s.setEtat(EtatSession.planifiee);
            } else if (today.after(s.getDateFin())) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }*/
        //sessions.forEach(Session::updateEtat);

        sessions.forEach(s -> {
            s.updateEtat();
            sessionRepository.save(s); // 🔥 AJOUT ICI
        });

        return sessions;
    }

    public List<Session> getByModule(Long moduleId) {
        List<Session> sessions = sessionRepository.findByModuleTenantId(moduleId);
        Date today = new Date();

        // 🔥 Ajoutez cette boucle pour calculer l'état avant de renvoyer la liste

        /*for (Session s : sessions) {

            if (today.before(s.getDateDebut())) {
                s.setEtat(EtatSession.planifiee);
            } else if (today.after(s.getDateFin())) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }*/
        //sessions.forEach(Session::updateEtat);
        sessions.forEach(s -> {
            s.updateEtat();
            sessionRepository.save(s); // 🔥 AJOUT ICI
        });
        return sessions;
    }

    /*public Session addSession(Long moduleTenantId, Session session, Long userId) {

        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow();

        if (!mt.isEstActif()) {
            throw new RuntimeException("Vous devez activer le module avant d'ajouter une session.");
        }

        Utilisateur user = userRepository.findById(userId)
                .orElseThrow();

        if (!mt.getTenant().getIdTenant().equals(user.getTenant().getIdTenant())) {
            throw new RuntimeException("Accès interdit");
        }

        Date today = new Date();

        if (!session.getDateDebut().after(today)) {
            throw new RuntimeException("Date début invalide");
        }

        if (!session.getDateFin().after(session.getDateDebut())) {
            throw new RuntimeException("Date fin invalide");
        }

        // conflict
        List<Session> conflicts =
                sessionRepository.findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        moduleTenantId,
                        session.getDateFin(),
                        session.getDateDebut()
                );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Conflit de session");
        }

        // ✅ logique avecTest
        if (!mt.isAvecTest()) {
            session.setDureeMax(null);
            session.setNbreQuestionTechnique(null);
        }

        session.setModuleTenant(mt);




        return sessionRepository.save(session);
    }*/

    public Session addSession(List<Long> moduleTenantIds, Session session, Long targetId) {
        Long tenantId = resolveTenantId(targetId);

        // 1. Récupérer tous les modules sélectionnés
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(moduleTenantIds);

        if (modules.isEmpty()) {
            throw new RuntimeException("Une session doit contenir au moins un module.");
        }

        // 2. Vérifications de sécurité et d'activation
        for (ModuleTenant mt : modules) {
            if (!mt.isEstActif()) {
                throw new RuntimeException("Le module " + mt.getModule().getNom() + " n'est pas actif.");
            }
            if (!mt.getTenant().getIdTenant().equals(tenantId)) {
                throw new RuntimeException("Accès interdit pour le module : " + mt.getModule().getNom());
            }

            // Vérification des conflits par module
            List<Session> conflicts = sessionRepository.findConflictsForModule(
                    mt.getId(), session.getDateFin(), session.getDateDebut());
            if (!conflicts.isEmpty()) {
                throw new RuntimeException("Conflit de date pour le module : " + mt.getModule().getNom());
            }
        }

        // 3. Assigner la liste des modules à la session
        session.setModulesTenants(modules);

        // Note: Si vous avez plusieurs modules, les champs dureeMax et nbreQuestionTechnique
        // deviennent globaux à la session. Si chaque module doit avoir sa propre durée,
        // il faudra déplacer ces champs dans une entité de liaison.

        return sessionRepository.save(session);
    }

    /*public Session updateSession(Long id, Session updated, Long userId) {

        Session s = sessionRepository.findById(id).orElseThrow();

        Date today = new Date();

        if (!updated.getDateDebut().after(today)) {
            throw new RuntimeException("Date début invalide");
        }

        if (!updated.getDateFin().after(updated.getDateDebut())) {
            throw new RuntimeException("Date fin invalide");
        }

        s.setTitre(updated.getTitre());
        s.setDateDebut(updated.getDateDebut());
        s.setDateFin(updated.getDateFin());
        s.setDureeMax(updated.getDureeMax());
        s.setNbreQuestionTechnique(updated.getNbreQuestionTechnique());




        return sessionRepository.save(s);
    }*/


    @Transactional
    public Session updateSession(Long id, SessionInscDTO dto, Long userId) {
        // 1. On récupère la session
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        // 2. Mise à jour des infos de base
        session.setTitre(dto.getNomSession());
        session.setDateDebut(dto.getDateDebutInsc());
        session.setDateFin(dto.getDateFinInsc());
        session.setDureeMax(dto.getDureeMax());
        session.setNbreQuestionTechnique(dto.getNbreQuestionTechnique());

        // 3. Mise à jour de la liste des modules (ManyToMany)
        if (dto.getModulesTenantsIds() != null) {
            session.getModulesTenants().clear(); // On vide les anciens liens

            for (Long mId : dto.getModulesTenantsIds()) {
                ModuleTenant mt = moduleTenantRepository.findById(mId)
                        .orElseThrow(() -> new RuntimeException("Module introuvable : " + mId));
                session.getModulesTenants().add(mt); // On ajoute l'entité gérée par Hibernate
            }
        }

        return sessionRepository.save(session);
    }



    public void deleteSession(Long id, Long userId) {
        sessionRepository.deleteById(id);
    }
    public List<ModuleTenant> getModules(Long targetId) {

        Long tenantId = resolveTenantId(targetId);

        return moduleTenantRepository.findActiveByTenantId(tenantId);
    }
}