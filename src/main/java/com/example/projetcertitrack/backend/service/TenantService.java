package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.entity.Tenant;
import com.example.projetcertitrack.backend.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final TenantRepository repository;

    public List<Tenant> getAll() { return repository.findAll(); }

    public Tenant save(Tenant tenant) { return repository.save(tenant); }

    public void delete(Long id) { repository.deleteById(id); }

    public Tenant toggleStatus(Long id) {
        Tenant t = repository.findById(id).orElseThrow();
        t.setStatut(!t.isStatut());
        return repository.save(t);
    }
}