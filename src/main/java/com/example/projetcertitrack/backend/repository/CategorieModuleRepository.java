package com.example.projetcertitrack.backend.repository;
import com.example.projetcertitrack.backend.entity.categorieModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieModuleRepository extends JpaRepository<categorieModule, Long> {
    // Optionnel : trouver une catégorie par son nom
    boolean existsByNom(String nom);
}
