package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<Module, Long> {


    Optional<Module> findByNom(String nom);
    List<Module> findByDisponibiliteTrue();


    @Modifying
    @Query("UPDATE Module m SET m.disponibilite = :status WHERE m.idModule IN :ids")
    void updateStatusForIds(@Param("status") boolean status, @Param("ids") List<Long> ids);



    List<Module> findByCategorieModuleId(Long id);
    @Query("SELECT m, COUNT(i) as countCandidats " +
            "FROM Module m " +
            "LEFT JOIN m.moduleTenants mt " +
            "LEFT JOIN Inscription i ON i.moduleTenant = mt " +
            "GROUP BY m " +
            "ORDER BY countCandidats ASC")
    List<Object[]> findBottom5Modules(Pageable pageable);
}