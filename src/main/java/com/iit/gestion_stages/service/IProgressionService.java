package com.iit.gestion_stages.service;

import java.util.List;
import com.iit.gestion_stages.model.Progression;

public interface IProgressionService {

    List<Progression> findByStage(Long stageId);

    Progression declarer(Long stageId,
                         Progression progression);

    Progression modifier(Long id,
                         Progression progression);

    Progression valider(Long id);

    Progression demanderCorrection(Long id);
}