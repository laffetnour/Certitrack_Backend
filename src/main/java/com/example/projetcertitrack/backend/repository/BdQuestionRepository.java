package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.BdQuestion;
//import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.entity.NatureQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BdQuestionRepository extends JpaRepository<BdQuestion, Long> {

    /*Optional<BdQuestion> findByTexteAndCategorieQuestion(String texte, CategorieQuestion categorieQuestion);

    @Query("SELECT DISTINCT q FROM BdQuestion q " +
            "LEFT JOIN FETCH q.reponses " +
            "LEFT JOIN FETCH q.categorieQuestion")
    List<BdQuestion> findAllOptimized();

    Optional<BdQuestion> findByTexteAndCategorieQuestion_Nom(String texte, String nomCat);*/

    Optional<BdQuestion> findByTexteAndModule(String texte, Module module);
    Optional<BdQuestion> findByTexteAndNature(String texte, NatureQuestion nature);

    @Query("SELECT q FROM BdQuestion q WHERE (q.module.idModule = :moduleId AND q.nature = 'technique') OR (q.nature = 'comportementale')")
    List<BdQuestion> findQuestionsForModule(@Param("moduleId") Long moduleId);

    //ajouter générer test
    // ✅ TECHNIQUES (liées au module)
    /*List<BdQuestion> findByModule_IdModuleAndNature(Long moduleId, NatureQuestion nature);

    // 🔥 COMPORTEMENTALES (GLOBAL — sans module)
    List<BdQuestion> findByNature(NatureQuestion nature);*/

    List<BdQuestion> findByModule_IdModuleAndNatureAndStatutTrue(Long moduleId, NatureQuestion nature);

    List<BdQuestion> findByNatureAndStatutTrue(NatureQuestion nature);

}