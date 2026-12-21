package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Livrable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** progressionId facultatif : livrable général si null. */
public record LivrableRequest(
        @NotBlank(message = "Le titre est obligatoire.") @Size(max = 255) String titre,
        @Size(max = 2000) String description,
        @Size(max = 2048) String lien,
        Long progressionId) {

    public Livrable versEntite() {
        Livrable l = new Livrable();
        l.setTitre(Texte.nettoyer(titre));
        l.setDescription(Texte.videVersNull(description));
        l.setLien(Texte.videVersNull(lien));
        return l;
    }
}
