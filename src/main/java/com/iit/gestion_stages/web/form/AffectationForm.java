package com.iit.gestion_stages.web.form;

import jakarta.validation.constraints.NotNull;

/**
 * Affectation d'un enseignant encadrant a un stage.
 */
public class AffectationForm {

    @NotNull(message = "Veuillez choisir un enseignant.")
    private Long enseignantId;

    public AffectationForm() {
    }

    public AffectationForm(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }
}
