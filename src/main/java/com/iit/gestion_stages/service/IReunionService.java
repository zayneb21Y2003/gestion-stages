package com.iit.gestion_stages.service;

import java.util.List;
import com.iit.gestion_stages.model.Reunion;

public interface IReunionService {

    List<Reunion> findByStage(Long stageId);

    Reunion create(Long stageId, Reunion reunion);

    Reunion update(Long id, Reunion reunion);

    void delete(Long id);
}