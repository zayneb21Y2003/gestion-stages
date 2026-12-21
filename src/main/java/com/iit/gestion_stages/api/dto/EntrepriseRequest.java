package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Entreprise;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseRequest(
        @NotBlank(message = "Le nom est obligatoire.") @Size(max = 255) String nom,
        @NotBlank(message = "L'adresse est obligatoire.") @Size(max = 255) String adresse,
        @Email(message = "Email invalide.") @Size(max = 255) String email,
        @Size(max = 30) String telephone) {

    public Entreprise versEntite() {
        return new Entreprise(Texte.nettoyer(nom), Texte.nettoyer(adresse),
                Texte.videVersNull(email), Texte.videVersNull(telephone));
    }
}
