package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Enseignant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnseignantRequest(
        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 50) String nom,
        @NotBlank(message = "Le prénom est obligatoire.") @Size(max = 50) String prenom,
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "Email invalide.") String email,
        @Size(max = 100) String motDePasse,
        @NotBlank(message = "La spécialité est obligatoire.") @Size(max = 100) String specialite) {

    public Enseignant versEntite() {
        return new Enseignant(Texte.nettoyer(nom), Texte.nettoyer(prenom),
                Texte.nettoyer(email), motDePasse, Texte.nettoyer(specialite));
    }
}
