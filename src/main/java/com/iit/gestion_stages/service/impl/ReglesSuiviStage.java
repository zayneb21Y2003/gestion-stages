package com.iit.gestion_stages.service.impl;

import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;

//- Ne nécessite aucune annotation Spring.
//- Ne nécessite aucune injection par constructeur.
//- Ne modifie pas la base de données.
//- Centralise les restrictions métier dépendant du statut du stage.
public final class ReglesSuiviStage {

    private ReglesSuiviStage() {
    }

    // Progressions, livrables et reunions

    public static void verifierStageEnCours(Stage stage) {

        if (stage.getStatut() != StatutStage.EN_COURS) {

            throw new BusinessException(
                    "Cette operation est autorisee "
                    + "uniquement pour un stage en cours.");
        }
    }

    // Observations pendant et apres validation

    public static void verifierObservationAutorisee(
            Stage stage) {

        if (stage.getStatut() != StatutStage.EN_COURS

                && stage.getStatut() != StatutStage.TERMINE) {

            throw new BusinessException(
                    "Les observations sont autorisees "
                    + "uniquement pour un stage en cours "
                    + "ou termine.");
        }
    }
}