package com.iit.gestion_stages.api.dto;

import java.util.List;

/**
 * Tout le dossier d'un stage en un seul appel (page "détail" côté Angular).
 * suiviAccessible = false quand le stage n'est pas encore accepté :
 * les listes sont alors vides.
 */
public record SuiviStageDTO(StageDTO stage,
                            boolean suiviAccessible,
                            List<ReunionDTO> reunions,
                            List<ProgressionDTO> progressions,
                            List<LivrableDTO> livrables,
                            List<ObservationDTO> observations) {
}
