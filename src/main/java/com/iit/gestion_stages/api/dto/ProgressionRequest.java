package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Progression;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Les dates et le statut ne sont PAS envoyés par le client : le serveur les calcule. */
public record ProgressionRequest(
        @NotBlank(message = "Le titre est obligatoire.") @Size(max = 255) String titre,
        @NotBlank(message = "La description est obligatoire.") @Size(max = 3000) String description) {

    public Progression versEntite() {
        Progression p = new Progression();
        p.setTitre(Texte.nettoyer(titre));
        p.setDescription(Texte.nettoyer(description));
        return p;
    }
}
