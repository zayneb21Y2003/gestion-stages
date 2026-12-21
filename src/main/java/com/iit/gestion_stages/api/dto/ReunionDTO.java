package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Reunion;

public record ReunionDTO(Long id, LocalDateTime dateHeure, String objet,
                         String compteRendu, Long stageId) {

    public static ReunionDTO from(Reunion r) {
        return new ReunionDTO(r.getId(), r.getDateHeure(), r.getObjet(),
                r.getCompteRendu(), r.getStage().getId());
    }
}
