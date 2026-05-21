package com.example.projetcertitrack.backend.repository;

import com.example.projetcertitrack.backend.entity.BdQuestion;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.entity.NatureQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BdQuestionRepository extends JpaRepository<BdQuestion, Long>
{

    Optional<BdQuestion> findByTexteAndModule(String texte, Module module);
    Optional<BdQuestion> findByTexteAndNature(String texte, NatureQuestion nature);

    @Query("SELECT q FROM BdQuestion q WHERE (q.module.idModule = :moduleId AND q.nature = 'technique') " +
            "OR (q.nature = 'comportementale')")
    List<BdQuestion> findQuestionsForModule(@Param("moduleId") Long moduleId);


    List<BdQuestion> findByModule_IdModuleAndNatureAndStatutTrue(Long moduleId, NatureQuestion nature);

    List<BdQuestion> findByNatureAndStatutTrue(NatureQuestion nature);

}