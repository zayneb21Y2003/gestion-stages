package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.Progression;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Declaration / modification de l'avancement par l'etudiant.
 */
public class ProgressionForm {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 255, message = "Le titre est trop long.")
    private String titre;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 3000, message = "La description ne doit pas dépasser 3000 caractères.")
    private String description;

    public static ProgressionForm depuis(Progression progression) {

        ProgressionForm form = new ProgressionForm();
        form.setId(progression.getId());
        form.setTitre(progression.getTitre());
        form.setDescription(progression.getDescription());
        return form;
    }

    public Progression versEntite() {

        Progression progression = new Progression();
        progression.setTitre(FormUtils.nettoyer(titre));
        progression.setDescription(FormUtils.nettoyer(description));
        return progression;
    }

    public boolean isNouveau() {
        return id == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
