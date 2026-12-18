package com.iit.gestion_stages.security;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.service.IUtilisateurService;
import com.iit.gestion_stages.model.enums.StatutStage;
//- L'isolation des données entre les étudiants.
//- Les droits de l'enseignant avant et après acceptation de l'encadrement.
//- Les droits exclusifs de l'administrateur.
//- Les autorisations de consultation des stages et de leur suivi.
//- La compatibilité avec les nouvelles règles métier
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
    
    public void verifierConsultationSuivi(Stage stage) {

        // Verifier d'abord les droits sur le stage
        verifierConsultationStage(stage);

        Utilisateur utilisateur = utilisateurConnecte();

        // L'administrateur conserve son droit de supervision
        if (utilisateur instanceof Administrateur) {
            return;
        }

        // Les autres utilisateurs peuvent consulter
        // uniquement le suivi des stages acceptes

        StatutStage statut = stage.getStatut();

        if (statut != StatutStage.EN_COURS
                && statut != StatutStage.TERMINE
                && statut != StatutStage.INTERROMPU) {

            throw new ForbiddenOperationException(
                    "Le suivi pedagogique de ce stage "
                    + "n'est pas accessible.");
        }
    }
}
