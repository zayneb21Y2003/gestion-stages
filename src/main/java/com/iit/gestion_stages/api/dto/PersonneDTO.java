package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Utilisateur;

/** Résumé d'une personne (étudiant, enseignant...) : jamais le mot de passe. */
public record PersonneDTO(Long id, String nom, String prenom) {

    public static PersonneDTO from(Utilisateur u) {
        return u == null ? null : new PersonneDTO(u.getId(), u.getNom(), u.getPrenom());
    }
}
