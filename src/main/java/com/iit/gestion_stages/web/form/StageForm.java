package com.iit.gestion_stages.web.form;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.iit.gestion_stages.model.Stage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de creation / modification d'un stage.
 * L'etudiant n'est choisi qu'a la creation (le service ne permet pas
 * de le changer ensuite) : sa presence est verifiee par le controleur.
 */
public class StageForm {

    private Long id;

    @NotBlank(message = "Le sujet est obligatoire.")
    @Size(max = 255, message = "Le sujet est trop long.")
    private String sujet;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères.")
    private String description;

    @NotNull(message = "La date de début est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    private Long etudiantId;

    @NotNull(message = "Veuillez choisir une entreprise.")
    private Long entrepriseId;

    public static StageForm depuis(Stage stage) {

        StageForm form = new StageForm();
        form.setId(stage.getId());
        form.setSujet(stage.getSujet());
        form.setDescription(stage.getDescription());
        form.setDateDebut(stage.getDateDebut());
        form.setDateFin(stage.getDateFin());

        if (stage.getEtudiant() != null) {
            form.setEtudiantId(stage.getEtudiant().getId());
        }
        if (stage.getEntreprise() != null) {
            form.setEntrepriseId(stage.getEntreprise().getId());
        }
        return form;
    }

    /** Donnees du stage (l'etudiant et l'entreprise sont passes par id au service). */
    public Stage versEntite() {

        Stage stage = new Stage();
        stage.setSujet(FormUtils.nettoyer(sujet));
        stage.setDescription(FormUtils.videVersNull(description));
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);
        return stage;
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

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }
}
