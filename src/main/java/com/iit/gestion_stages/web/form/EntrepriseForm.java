package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.Entreprise;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de creation / modification d'une entreprise d'accueil.
 */
public class EntrepriseForm {

    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire.")
    @Size(max = 255, message = "Le nom est trop long.")
    private String nom;

    @NotBlank(message = "L'adresse est obligatoire.")
    @Size(max = 255, message = "L'adresse est trop longue.")
    private String adresse;

    @Email(message = "Le format de l'email est invalide.")
    @Size(max = 255, message = "L'email est trop long.")
    private String email;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères.")
    private String telephone;

    public static EntrepriseForm depuis(Entreprise entreprise) {

        EntrepriseForm form = new EntrepriseForm();
        form.setId(entreprise.getId());
        form.setNom(entreprise.getNom());
        form.setAdresse(entreprise.getAdresse());
        form.setEmail(entreprise.getEmail());
        form.setTelephone(entreprise.getTelephone());
        return form;
    }

    public Entreprise versEntite() {

        return new Entreprise(
                FormUtils.nettoyer(nom),
                FormUtils.nettoyer(adresse),
                FormUtils.videVersNull(email),
                FormUtils.videVersNull(telephone));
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

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
