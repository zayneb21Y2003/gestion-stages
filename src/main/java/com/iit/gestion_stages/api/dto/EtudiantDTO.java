package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Etudiant;

public record EtudiantDTO(Long id, String nom, String prenom, String email,
                          String matricule, String filiere, String niveau) {

    public static EtudiantDTO from(Etudiant e) {
        return new EtudiantDTO(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(),
                e.getMatricule(), e.getFiliere(), e.getNiveau());
    }
}
