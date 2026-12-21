package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Reunion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReunionRequest(
        @NotNull(message = "La date et l'heure sont obligatoires.") LocalDateTime dateHeure,
        @NotBlank(message = "L'objet est obligatoire.") @Size(max = 255) String objet,
        @Size(max = 3000) String compteRendu) {

    public Reunion versEntite() {
        Reunion r = new Reunion();
        r.setDateHeure(dateHeure);
        r.setObjet(Texte.nettoyer(objet));
        r.setCompteRendu(Texte.videVersNull(compteRendu));
        return r;
    }
}
