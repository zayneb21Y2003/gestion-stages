package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record SoutenanceRequest(
        @NotNull(message = "La date de soutenance est obligatoire.")
        @Future(message = "La date de soutenance doit être future.")
        LocalDateTime dateSoutenance) {
}
