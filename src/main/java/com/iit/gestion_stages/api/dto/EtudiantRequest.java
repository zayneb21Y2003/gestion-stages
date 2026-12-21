package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Etudiant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corps JSON pour créer / modifier un étudiant (mot de passe facultatif en modification). */
public record EtudiantRequest(
        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 50) String nom,
        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 50) String prenom,
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "Email invalide.") String email,
        @Size(max = 100) String motDePasse,
        @NotBlank(message = "Le matricule est obligatoire.") @Size(max = 50) String matricule,
        @NotBlank(message = "La filière est obligatoire.") @Size(max = 100) String filiere,
        @NotBlank(message = "Le niveau est obligatoire.") @Size(max = 50) String niveau) {

    public Etudiant versEntite() {
        return new Etudiant(Texte.nettoyer(nom), Texte.nettoyer(prenom),
                Texte.nettoyer(email), motDePasse, Texte.nettoyer(matricule),
                Texte.nettoyer(filiere), Texte.nettoyer(niveau));
    }
}
