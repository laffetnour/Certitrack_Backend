/*package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.ModuleTenant;
import com.example.projetcertitrack.backend.entity.EtatSession;
import com.example.projetcertitrack.backend.entity.Utilisateur;
import com.example.projetcertitrack.backend.repository.ModuleTenantRepository;
import com.example.projetcertitrack.backend.repository.SessionTestRepository;
import com.example.projetcertitrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionTestService {

    private final SessionTestRepository sessionTestRepository;
    private final ModuleTenantRepository moduleTenantRepository;
    private final UserRepository utilisateurRepository;

    public List<SessionTest> getSessionsByModuleTenant(Long moduleTenantId) {
        return sessionTestRepository.findByModuleTenantId(moduleTenantId);
    }



    public List<SessionTest> getSessionsByEtat(EtatSession etat) {
        return sessionTestRepository.findByEtat(etat);
    }


    @Transactional
    public SessionTest addSessionTest(Long moduleTenantId, SessionTest sessionTest, Long userId) {

        ModuleTenant mt = moduleTenantRepository.findById(moduleTenantId)
                .orElseThrow(() -> new RuntimeException("ModuleTenant non trouvé"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ MULTI-TENANT
        if (!mt.getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à ce module");
        }

        Date today = new Date();

        // ✅ règles métier (tu gardes ton code)
        if (!sessionTest.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        if (!sessionTest.getDateFin().after(sessionTest.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        // Dans SessionTestService.java
        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        moduleTenantId,
                        sessionTest.getDateFin(),
                        sessionTest.getDateDebut()
                );

        if (conflicts != null && !conflicts.isEmpty()) {
            throw new RuntimeException("Une session existe déjà dans cet intervalle pour ce module");
        }

        sessionTest.setModuleTenant(mt);

        if (sessionTest.getDateFin().before(today)) {
            sessionTest.setEtat(EtatSession.cloturee);
        } else {
            sessionTest.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(sessionTest);
    }




    @Transactional
    public SessionTest updateSession(Long sessionId, SessionTest sessionUpdate, Long userId) {

        SessionTest st = sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ MULTI-TENANT
        if (!st.getModuleTenant().getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à cette session");
        }

        Date today = new Date();

        // ✅ règles métier (tu gardes ton code)
        if (!sessionUpdate.getDateDebut().after(today)) {
            throw new RuntimeException("La date début doit être après aujourd'hui");
        }

        if (!sessionUpdate.getDateFin().after(sessionUpdate.getDateDebut())) {
            throw new RuntimeException("Date fin doit être après date début");
        }

        List<SessionTest> conflicts = sessionTestRepository
                .findByModuleTenantIdAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        st.getModuleTenant().getId(),
                        sessionUpdate.getDateFin(),
                        sessionUpdate.getDateDebut()
                )
                .stream()
                .filter(s -> !s.getIdSessionTest().equals(sessionId))
                .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Conflit avec une autre session du même module");
        }

        // ✅ update
        st.setTitre(sessionUpdate.getTitre());
        st.setDateDebut(sessionUpdate.getDateDebut());
        st.setDateFin(sessionUpdate.getDateFin());
        st.setDureeMax(sessionUpdate.getDureeMax());
        st.setNbreQuestionTechnique(sessionUpdate.getNbreQuestionTechnique());
        st.setNbreQuestionComportementale(sessionUpdate.getNbreQuestionComportementale());

        if (st.getDateFin().before(today)) {
            st.setEtat(EtatSession.cloturee);
        } else {
            st.setEtat(EtatSession.enCours);
        }

        return sessionTestRepository.save(st);
    }




    public SessionTest getSessionById(Long sessionId) {
        return sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));
    }


    @Transactional
    public void deleteSession(Long sessionId, Long userId) {

        SessionTest st = sessionTestRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("Utilisateur sans tenant");
        }

        Long userTenantId = user.getTenant().getIdTenant();

        // 🔥 SÉCURITÉ
        if (!st.getModuleTenant().getTenant().getIdTenant().equals(userTenantId)) {
            throw new RuntimeException("Accès interdit à cette session");
        }

        sessionTestRepository.delete(st);
    }

    public List<ModuleTenant> getActiveModulesByUserTenant(Long idUtilisateur) {
        // 1. Trouver l'utilisateur et son tenant
        Utilisateur user = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (user.getTenant() == null) {
            throw new RuntimeException("L'utilisateur n'est rattaché à aucun établissement.");
        }

        // 2. Récupérer l'ID du tenant
        Long tenantId = user.getTenant().getIdTenant();

        // 3. Utiliser la méthode existante du repository pour filtrer
        return moduleTenantRepository.findActiveWithTest(tenantId);
    }



    public List<SessionTest> getSessionsByUserTenant(Long userId) {

        Utilisateur user = utilisateurRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Long tenantId = user.getTenant().getIdTenant();

        // ✅ NE PAS modifier la base dans un GET
        List<SessionTest> sessions = sessionTestRepository.findByTenantId(tenantId);

        Date today = new Date();

        for (SessionTest s : sessions) {
            if (s.getDateFin().before(today)) {
                s.setEtat(EtatSession.cloturee);
            } else {
                s.setEtat(EtatSession.enCours);
            }
        }

        return sessions;
    }
}*/