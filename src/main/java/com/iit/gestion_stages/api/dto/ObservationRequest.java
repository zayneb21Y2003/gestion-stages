package com.iit.gestion_stages.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Observation générale si progressionId et livrableId sont null,
 * sinon ciblée (une seule cible à la fois).
 */
public record ObservationRequest(
        @NotBlank(message = "Le contenu est obligatoire.") @Size(max = 3000) String contenu,
        Long progressionId,
        Long livrableId) {
}
