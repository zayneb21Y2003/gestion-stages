package com.iit.gestion_stages.api.dto;

import java.time.LocalDate;

import com.iit.gestion_stages.model.Stage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** etudiantId est utilisé seulement à la création. */
public record StageRequest(
        @NotBlank(message = "Le sujet est obligatoire.") @Size(max = 255) String sujet,
        @Size(max = 2000) String description,
        @NotNull(message = "La date de début est obligatoire.") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire.") LocalDate dateFin,
        Long etudiantId,
        @NotNull(message = "Veuillez choisir une entreprise.") Long entrepriseId) {

    public Stage versEntite() {
        Stage s = new Stage();
        s.setSujet(Texte.nettoyer(sujet));
        s.setDescription(Texte.videVersNull(description));
        s.setDateDebut(dateDebut);
        s.setDateFin(dateFin);
        return s;
    }
}
