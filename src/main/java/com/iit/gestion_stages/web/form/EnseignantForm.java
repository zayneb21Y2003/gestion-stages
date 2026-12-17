package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.Enseignant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de creation / modification d'un enseignant.
 * A la modification, un mot de passe vide conserve l'ancien.
 */
public class EnseignantForm {

    private Long id;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 50, message = "Le prénom ne doit pas dépasser 50 caractères.")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Le format de l'email est invalide.")
    @Size(max = 255, message = "L'email est trop long.")
    private String email;

    @Size(max = 100, message = "Le mot de passe est trop long.")
    private String motDePasse;

    @NotBlank(message = "La spécialité est obligatoire.")
    @Size(max = 100, message = "La spécialité ne doit pas dépasser 100 caractères.")
    private String specialite;

    public static EnseignantForm depuis(Enseignant enseignant) {

        EnseignantForm form = new EnseignantForm();
        form.setId(enseignant.getId());
        form.setNom(enseignant.getNom());
        form.setPrenom(enseignant.getPrenom());
        form.setEmail(enseignant.getEmail());
        form.setSpecialite(enseignant.getSpecialite());
        return form;
    }

    public Enseignant versEntite() {

        return new Enseignant(
                FormUtils.nettoyer(nom),
                FormUtils.nettoyer(prenom),
                FormUtils.nettoyer(email),
                motDePasse,
                FormUtils.nettoyer(specialite));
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
}
