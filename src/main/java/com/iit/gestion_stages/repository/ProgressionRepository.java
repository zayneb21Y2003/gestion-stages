package com.iit.gestion_stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.enums.StatutProgression;

public interface ProgressionRepository
        extends JpaRepository<Progression, Long> {

    List<Progression> findByStageId(Long stageId);

    List<Progression> findByStageIdAndStatut(
            Long stageId, StatutProgression statut);

    long countByStageIdAndStatut(
            Long stageId, StatutProgression statut);
}