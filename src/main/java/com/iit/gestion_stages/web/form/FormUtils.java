package com.iit.gestion_stages.web.form;

/**
 * Normalisation des champs facultatifs saisis dans les formulaires.
 */
final class FormUtils {

    private FormUtils() {
    }

    /** Retourne null pour une chaine vide, sinon la chaine sans espaces superflus. */
    static String videVersNull(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return valeur.trim();
    }

    /** Retire les espaces superflus sans transformer une chaine vide. */
    static String nettoyer(String valeur) {
        return valeur == null ? null : valeur.trim();
    }
}
