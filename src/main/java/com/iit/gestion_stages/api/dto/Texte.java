package com.iit.gestion_stages.api.dto;

/** Petits utilitaires de nettoyage des chaînes reçues en JSON. */
final class Texte {

    private Texte() { }

    static String nettoyer(String v) {
        return v == null ? null : v.trim();
    }

    static String videVersNull(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }
}
