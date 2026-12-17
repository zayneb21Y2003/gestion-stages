package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.Livrable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Depot d'un livrable (lien et/ou description), avec une progression
 * facultative. Les regles "description ou lien obligatoire" et
 * "lien HTTP/HTTPS" sont verifiees par le service.
 */
public class LivrableForm {

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 255, message = "Le titre est trop long.")
    private String titre;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères.")
    private String description;

    @Size(max = 2048, message = "Le lien est trop long.")
    private String lien;

    // Facultatif
    private Long progressionId;

    public Livrable versEntite() {

        Livrable livrable = new Livrable();
        livrable.setTitre(FormUtils.nettoyer(titre));
        livrable.setDescription(FormUtils.videVersNull(description));
        livrable.setLien(FormUtils.videVersNull(lien));
        return livrable;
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

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public Long getProgressionId() {
        return progressionId;
    }

    public void setProgressionId(Long progressionId) {
        this.progressionId = progressionId;
    }
}
