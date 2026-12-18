package com.iit.gestion_stages.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;

public interface IStageService {

    List<Stage> findAll();

    Stage findById(Long id);

    Stage create(Stage stage, Long etudiantId,
                 Long entrepriseId);

    Stage update(Long id, Stage stage,
                 Long entrepriseId);

    void delete(Long id);

    Stage affecterEncadrant(Long stageId,
                            Long enseignantId);

    Stage changerStatut(Long id, StatutStage statut);

    List<Stage> findByEtudiant(Long etudiantId);

    List<Stage> findByEnseignant(Long enseignantId);

    Map<String, Long> getStatistiques();
    
    Stage accepterEncadrement(Long stageId);

    Stage refuserEncadrement(Long stageId);

    Stage validerStage(Long stageId);

    Stage interrompreStage(Long stageId);

    Stage annulerStage(Long stageId);

    Stage programmerSoutenance(
            Long stageId, LocalDateTime dateSoutenance);

    Stage annulerSoutenance(Long stageId);

    Stage confirmerSoutenance(Long stageId);
    
    
}