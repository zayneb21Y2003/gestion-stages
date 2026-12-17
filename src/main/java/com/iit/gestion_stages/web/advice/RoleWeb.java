package com.iit.gestion_stages.web.advice;

import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.model.Enseignant;
import com.iit.gestion_stages.model.Etudiant;
import com.iit.gestion_stages.model.Utilisateur;

/**
 * Determine le role "web" d'un utilisateur (utilise par la navbar
 * et par la redirection de la page d'accueil).
 */
public final class RoleWeb {

    public static final String ADMIN = "ADMIN";
    public static final String ENSEIGNANT = "ENSEIGNANT";
    public static final String ETUDIANT = "ETUDIANT";

    private RoleWeb() {
    }

    public static String de(Utilisateur utilisateur) {

        if (utilisateur instanceof Administrateur) {
            return ADMIN;
        }
        if (utilisateur instanceof Enseignant) {
            return ENSEIGNANT;
        }
        if (utilisateur instanceof Etudiant) {
            return ETUDIANT;
        }
        return null;
    }
}
