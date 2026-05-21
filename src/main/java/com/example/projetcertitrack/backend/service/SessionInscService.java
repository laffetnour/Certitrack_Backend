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
public class SessionInscService
{

    private final SessionRepository sessionRepository;
    private final ModuleTenantRepository moduleTenantRepository;
    private final UserRepository userRepository;

    private Long resolveTenantId(Long id)
    {
        Optional<Utilisateur> user = userRepository.findById(id);
        if (user.isPresent() && user.get().getTenant() != null)
        {
            return user.get().getTenant().getIdTenant();
        }
        return id;
    }

    public List<Session> getMySessions(Long targetId)
    {

        Long tenantId = resolveTenantId(targetId);
        List<Session> sessions = sessionRepository.findByTenantId(tenantId);
        Date today = new Date();


        sessions.forEach(s -> {
            s.updateEtat();
            sessionRepository.save(s);
        });

        return sessions;
    }

    public List<Session> getByModule(Long moduleId)
    {
        List<Session> sessions = sessionRepository.findByModuleTenantId(moduleId);
        Date today = new Date();

        sessions.forEach(s -> {
            s.updateEtat();
            sessionRepository.save(s);
        });
        return sessions;
    }


    public Session addSession(List<Long> moduleTenantIds, Session session, Long targetId)
    {
        Long tenantId = resolveTenantId(targetId);
        List<ModuleTenant> modules = moduleTenantRepository.findAllById(moduleTenantIds);

        if (modules.isEmpty())
        {
            throw new RuntimeException("Une session doit contenir au moins un module.");
        }

        for (ModuleTenant mt : modules)
        {
            if (!mt.isEstActif()) {
                throw new RuntimeException("Le module " + mt.getModule().getNom() + " n'est pas actif.");
            }
            if (!mt.getTenant().getIdTenant().equals(tenantId))
            {
                throw new RuntimeException("Accès interdit pour le module : " + mt.getModule().getNom());
            }

            List<Session> conflicts = sessionRepository.findConflictsForModule(
                    mt.getId(), session.getDateFin(), session.getDateDebut());
            if (!conflicts.isEmpty())
            {
                throw new RuntimeException("Conflit de date pour le module : " + mt.getModule().getNom());
            }
        }

        session.setModulesTenants(modules);


        return sessionRepository.save(session);
    }

    @Transactional
    public Session updateSession(Long id, SessionInscDTO dto, Long userId)
    {
        Session session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        session.setTitre(dto.getNomSession());
        session.setDateDebut(dto.getDateDebutInsc());
        session.setDateFin(dto.getDateFinInsc());
        session.setDureeMax(dto.getDureeMax());
        session.setNbreQuestionTechnique(dto.getNbreQuestionTechnique());

        if (dto.getModulesTenantsIds() != null)
        {
            session.getModulesTenants().clear();

            for (Long mId : dto.getModulesTenantsIds())
            {
                ModuleTenant mt = moduleTenantRepository.findById(mId)
                        .orElseThrow(() -> new RuntimeException("Module introuvable : " + mId));
                session.getModulesTenants().add(mt);
            }
        }

        return sessionRepository.save(session);
    }


    public void deleteSession(Long id, Long userId) {
        sessionRepository.deleteById(id);
    }
    public List<ModuleTenant> getModules(Long targetId)
    {
        Long tenantId = resolveTenantId(targetId);
        return moduleTenantRepository.findActiveByTenantId(tenantId);
    }
}