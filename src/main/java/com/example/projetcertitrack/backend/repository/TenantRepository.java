package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, Long> { }

