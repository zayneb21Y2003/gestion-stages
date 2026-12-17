package com.iit.gestion_stages.web.form;

import com.iit.gestion_stages.model.Etudiant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de creation / modification d'un etudiant.
 * A la modification, un mot de passe vide conserve l'ancien
 * (regle appliquee par le service).
 */
public class EtudiantForm {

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

    @NotBlank(message = "Le matricule est obligatoire.")
    @Size(max = 50, message = "Le matricule ne doit pas dépasser 50 caractères.")
    private String matricule;

    @NotBlank(message = "La filière est obligatoire.")
    @Size(max = 100, message = "La filière ne doit pas dépasser 100 caractères.")
    private String filiere;

    @NotBlank(message = "Le niveau est obligatoire.")
    @Size(max = 50, message = "Le niveau ne doit pas dépasser 50 caractères.")
    private String niveau;

    public static EtudiantForm depuis(Etudiant etudiant) {

        EtudiantForm form = new EtudiantForm();
        form.setId(etudiant.getId());
        form.setNom(etudiant.getNom());
        form.setPrenom(etudiant.getPrenom());
        form.setEmail(etudiant.getEmail());
        form.setMatricule(etudiant.getMatricule());
        form.setFiliere(etudiant.getFiliere());
        form.setNiveau(etudiant.getNiveau());
        // Le mot de passe n'est jamais renvoye vers la vue
        return form;
    }

    public Etudiant versEntite() {

        return new Etudiant(
                FormUtils.nettoyer(nom),
                FormUtils.nettoyer(prenom),
                FormUtils.nettoyer(email),
                motDePasse,
                FormUtils.nettoyer(matricule),
                FormUtils.nettoyer(filiere),
                FormUtils.nettoyer(niveau));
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

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}
