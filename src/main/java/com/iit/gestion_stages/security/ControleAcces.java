package com.iit.gestion_stages.security;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.service.IUtilisateurService;

@Component
public class ControleAcces {

    private final IUtilisateurService utilisateurService;

    public ControleAcces(
            IUtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    public Utilisateur utilisateurConnecte() {
        return utilisateurService.getUtilisateurConnecte();
    }

    public void verifierAdmin() {

        if (!(utilisateurConnecte()
                instanceof Administrateur)) {

            throw new ForbiddenOperationException(
                    "Operation reservee a l'administrateur.");
        }
    }

    public void verifierEtudiant(Stage stage) {

        Utilisateur utilisateur = utilisateurConnecte();

        if (!(utilisateur instanceof Etudiant)
                || !Objects.equals(
                        utilisateur.getId(),
                        stage.getEtudiant().getId())) {

            throw new ForbiddenOperationException(
                    "Ce stage ne vous appartient pas.");
        }
    }

    public Enseignant verifierEnseignant(Stage stage) {

        Utilisateur utilisateur = utilisateurConnecte();

        if (!(utilisateur instanceof Enseignant)
                || stage.getEnseignant() == null
                || !Objects.equals(
                        utilisateur.getId(),
                        stage.getEnseignant().getId())) {

            throw new ForbiddenOperationException(
                    "Vous n'etes pas l'encadrant de ce stage.");
        }

        return (Enseignant) utilisateur;
    }

    public void verifierConsultationStage(Stage stage) {

        Utilisateur utilisateur = utilisateurConnecte();

        if (utilisateur instanceof Administrateur) {
            return;
        }

        if (utilisateur instanceof Etudiant
                && Objects.equals(
                    utilisateur.getId(),
                    stage.getEtudiant().getId())) {
            return;
        }

        if (utilisateur instanceof Enseignant
                && stage.getEnseignant() != null
                && Objects.equals(
                    utilisateur.getId(),
                    stage.getEnseignant().getId())) {
            return;
        }

        throw new ForbiddenOperationException(
                "Acces non autorise a ce stage.");
    }
}