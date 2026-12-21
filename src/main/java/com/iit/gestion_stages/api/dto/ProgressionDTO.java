package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.enums.StatutProgression;

public record ProgressionDTO(Long id, String titre, String description,
                             StatutProgression statut,
                             LocalDateTime dateDeclaration,
                             LocalDateTime dateDerniereModification,
                             Long stageId) {

    public static ProgressionDTO from(Progression p) {
        return new ProgressionDTO(p.getId(), p.getTitre(), p.getDescription(),
                p.getStatut(), p.getDateDeclaration(),
                p.getDateDerniereModification(), p.getStage().getId());
    }
}
