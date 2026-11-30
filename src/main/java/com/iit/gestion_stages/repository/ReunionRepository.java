package com.iit.gestion_stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Reunion;

public interface ReunionRepository
        extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageId(Long stageId);
}