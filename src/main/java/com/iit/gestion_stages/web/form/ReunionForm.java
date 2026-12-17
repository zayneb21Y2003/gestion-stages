package com.iit.gestion_stages.web.form;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.iit.gestion_stages.model.Reunion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de planification / modification d'une reunion de suivi.
 */
public class ReunionForm {

    private Long id;

    @NotNull(message = "La date et l'heure sont obligatoires.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeure;

    @NotBlank(message = "L'objet est obligatoire.")
    @Size(max = 255, message = "L'objet est trop long.")
    private String objet;

    @Size(max = 3000, message = "Le compte rendu ne doit pas dépasser 3000 caractères.")
    private String compteRendu;

    public static ReunionForm depuis(Reunion reunion) {

        ReunionForm form = new ReunionForm();
        form.setId(reunion.getId());
        form.setDateHeure(reunion.getDateHeure());
        form.setObjet(reunion.getObjet());
        form.setCompteRendu(reunion.getCompteRendu());
        return form;
    }

    public Reunion versEntite() {

        Reunion reunion = new Reunion();
        reunion.setDateHeure(dateHeure);
        reunion.setObjet(FormUtils.nettoyer(objet));
        reunion.setCompteRendu(FormUtils.videVersNull(compteRendu));
        return reunion;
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

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getObjet() {
        return objet;
    }

    public void setObjet(String objet) {
        this.objet = objet;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }
}
