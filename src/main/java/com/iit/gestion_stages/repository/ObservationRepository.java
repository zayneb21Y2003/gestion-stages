package com.iit.gestion_stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Observation;

public interface ObservationRepository
        extends JpaRepository<Observation, Long> {

    List<Observation> findByStageId(Long stageId);

    List<Observation> findByLivrableId(Long livrableId);

    List<Observation> findByProgressionId(
            Long progressionId);

    List<Observation> findByLivrable_Progression_Id(
            Long progressionId);

    List<Observation>
        findByStageIdAndLivrableIsNullAndProgressionIsNull(
            Long stageId);

    boolean existsByEnseignantId(Long enseignantId);
}