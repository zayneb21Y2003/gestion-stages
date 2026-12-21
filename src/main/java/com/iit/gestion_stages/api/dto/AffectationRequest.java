package com.iit.gestion_stages.api.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationRequest(
        @NotNull(message = "Veuillez choisir un enseignant.") Long enseignantId) {
}
