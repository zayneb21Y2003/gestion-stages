package com.iit.gestion_stages.api.dto;

import com.iit.gestion_stages.model.Entreprise;

public record EntrepriseDTO(Long id, String nom, String adresse, String email,
                            String telephone) {

    public static EntrepriseDTO from(Entreprise e) {
        return e == null ? null : new EntrepriseDTO(e.getId(), e.getNom(),
                e.getAdresse(), e.getEmail(), e.getTelephone());
    }
}
