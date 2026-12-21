package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Enseignant;

public record EnseignantDTO(Long id, String nom, String prenom, String email,
                            String specialite) {

    public static EnseignantDTO from(Enseignant e) {
        return new EnseignantDTO(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(),
                e.getSpecialite());
    }
}
