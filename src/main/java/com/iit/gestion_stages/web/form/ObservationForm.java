package com.iit.gestion_stages.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Observation / recommandation de l'encadrant.
 * Cible :
 *  - livrableId renseigne    : observation sur un livrable ;
 *  - progressionId renseigne : observation sur une progression ;
 *  - aucun des deux          : observation generale sur le stage.
 */
public class ObservationForm {

    @NotBlank(message = "Le contenu de l'observation est obligatoire.")
    @Size(max = 3000, message = "L'observation ne doit pas dépasser 3000 caractères.")
    private String contenu;

    private Long progressionId;

    private Long livrableId;

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public Long getProgressionId() {
        return progressionId;
    }

    public void setProgressionId(Long progressionId) {
        this.progressionId = progressionId;
    }

    public Long getLivrableId() {
        return livrableId;
    }

    public void setLivrableId(Long livrableId) {
        this.livrableId = livrableId;
    }
}
