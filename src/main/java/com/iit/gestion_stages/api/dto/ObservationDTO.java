package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Observation;

/** cible = STAGE (générale), PROGRESSION ou LIVRABLE. */
public record ObservationDTO(Long id, String contenu, LocalDateTime dateCreation,
                             PersonneDTO auteur, String cible,
                             Long progressionId, Long livrableId) {

    public static ObservationDTO from(Observation o) {
        String cible = o.getLivrable() != null ? "LIVRABLE"
                     : o.getProgression() != null ? "PROGRESSION"
                     : "STAGE";
        return new ObservationDTO(o.getId(), o.getContenu(), o.getDateCreation(),
                PersonneDTO.from(o.getEnseignant()), cible,
                o.getProgression() == null ? null : o.getProgression().getId(),
                o.getLivrable() == null ? null : o.getLivrable().getId());
    }
}
