package com.iit.gestion_stages.service.impl;

import com.iit.gestion_stages.exception.BusinessException;

public final class ValidationMetier {

    private ValidationMetier() {
    }

    public static void obligatoire(String valeur, String champ) {

        if (valeur == null || valeur.isBlank()) {

            throw new BusinessException(
                    champ + " est obligatoire.");
        }
    }

    public static boolean estVide(String valeur) {

        return valeur == null || valeur.isBlank();
    }
}