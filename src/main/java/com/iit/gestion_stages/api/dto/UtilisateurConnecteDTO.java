package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.model.Enseignant;
import com.iit.gestion_stages.model.Utilisateur;

/** Réponse de GET /api/me : qui est connecté et avec quel rôle. */
public record UtilisateurConnecteDTO(Long id, String nom, String prenom,
                                     String email, String role) {

    public static UtilisateurConnecteDTO from(Utilisateur u) {
        String role = (u instanceof Administrateur) ? "ADMIN"
                    : (u instanceof Enseignant) ? "ENSEIGNANT"
                    : "ETUDIANT";
        return new UtilisateurConnecteDTO(u.getId(), u.getNom(), u.getPrenom(),
                u.getEmail(), role);
    }
}
