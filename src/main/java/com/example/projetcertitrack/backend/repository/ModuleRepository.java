package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    // Pour filtrer les modules par catégorie
    List<Module> findByCategorieModuleId(Long id);
}