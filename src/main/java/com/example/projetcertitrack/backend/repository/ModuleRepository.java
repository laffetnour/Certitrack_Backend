package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    // Pour filtrer les modules par catégorie

    Optional<Module> findByNom(String nom);

    // Utile pour vos actions groupées (Bulk Actions) dans le contrôleur
    @Modifying
    @Query("UPDATE Module m SET m.disponibilite = :status WHERE m.idModule IN :ids")
    void updateStatusForIds(@Param("status") boolean status, @Param("ids") List<Long> ids);

    // Si vous voulez filtrer les modules par catégorie (utile pour Angular)

    List<Module> findByCategorieModuleId(Long id);
}