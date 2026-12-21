package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Livrable;

public record LivrableDTO(Long id, String titre, String description, String lien,
                          LocalDateTime dateDepot, Long stageId, Long progressionId) {

    public static LivrableDTO from(Livrable l) {
        return new LivrableDTO(l.getId(), l.getTitre(), l.getDescription(),
                l.getLien(), l.getDateDepot(), l.getStage().getId(),
                l.getProgression() == null ? null : l.getProgression().getId());
    }
}
