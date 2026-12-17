package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.enums.StatutStage;

import jakarta.validation.constraints.NotNull;

/**
 * Changement de statut d'un stage. Les transitions autorisees
 * sont controlees par le service.
 */
public class StatutForm {

    @NotNull(message = "Veuillez choisir un statut.")
    private StatutStage statut;

    public StatutForm() {
    }

    public StatutForm(StatutStage statut) {
        this.statut = statut;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }
}
