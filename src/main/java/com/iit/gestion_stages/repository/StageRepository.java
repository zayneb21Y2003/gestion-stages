package com.iit.gestion_stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;

public interface StageRepository
        extends JpaRepository<Stage, Long> {

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    List<Stage> findByStatut(StatutStage statut);

    long countByStatut(StatutStage statut);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEnseignantId(Long enseignantId);

    boolean existsByEntrepriseId(Long entrepriseId);
}