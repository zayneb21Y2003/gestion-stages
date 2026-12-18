package com.iit.gestion_stages.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.StatutProgression;
import com.iit.gestion_stages.repository.ProgressionRepository;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.*;

@Service
@Transactional
public class ProgressionServiceImpl
        implements IProgressionService {

    private final ProgressionRepository progressionRepos;
    private final IStageService stageService;
    private final ControleAcces acces;

    public ProgressionServiceImpl(
            ProgressionRepository progressionRepos,
            IStageService stageService,
            ControleAcces acces) {

        this.progressionRepos = progressionRepos;
        this.stageService = stageService;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Progression> findByStage(Long stageId) {

        Stage stage = stageService.findById(stageId);

        acces.verifierConsultationSuivi(stage);

        return progressionRepos.findByStageId(stageId);
    }
    @Override
    public Progression declarer(
            Long stageId, Progression donnees) {

        Stage stage = stageService.findById(stageId);

        acces.verifierEtudiant(stage);

        ReglesSuiviStage.verifierStageEnCours(stage);

        verifierDonnees(donnees);

        Progression progression = new Progression(
                donnees.getTitre(),
                donnees.getDescription(),
                stage
        );

        progression.setStatut(
                StatutProgression.EN_ATTENTE);

        return progressionRepos.save(progression);
    }

    @Override
    public Progression modifier(
            Long id, Progression donnees) {

        Progression progression = findById(id);

        acces.verifierEtudiant(progression.getStage());
        ReglesSuiviStage.verifierStageEnCours(
                progression.getStage());
        if (progression.getStatut()
                == StatutProgression.VALIDEE) {

            throw new BusinessException(
                "Une progression validee "
                + "ne peut plus etre modifiee.");
        }

        verifierDonnees(donnees);

     // Verifier si le travail a reellement change
     boolean modification =
             !Objects.equals(
                     progression.getTitre(),
                     donnees.getTitre())

             || !Objects.equals(
                     progression.getDescription(),
                     donnees.getDescription());

     // Aucun changement
     if (!modification) {
         return progression;
     }

     // Appliquer les modifications
     progression.setTitre(donnees.getTitre());

     progression.setDescription(
             donnees.getDescription());

     // Actualiser la date et remettre en attente
     progression.resoumettre();

     return progressionRepos.save(progression);
    }

    @Override
    public Progression valider(Long id) {

        Progression progression = findById(id);

        acces.verifierEnseignant(progression.getStage());
        ReglesSuiviStage.verifierStageEnCours(
                progression.getStage());

        verifierEnAttente(progression);

        progression.setStatut(
                StatutProgression.VALIDEE);

        return progressionRepos.save(progression);
    }

    @Override
    public Progression demanderCorrection(Long id) {

        Progression progression = findById(id);

        acces.verifierEnseignant(progression.getStage());
        ReglesSuiviStage.verifierStageEnCours(
                progression.getStage());
        verifierEnAttente(progression);

        progression.setStatut(
                StatutProgression.A_CORRIGER);

        return progressionRepos.save(progression);
    }

    private Progression findById(Long id) {

        return progressionRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Progression introuvable : " + id));
    }

    private void verifierDonnees(Progression progression) {

        ValidationMetier.obligatoire(
                progression.getTitre(), "Titre");

        ValidationMetier.obligatoire(
                progression.getDescription(), "Description");
    }

    private void verifierEnAttente(Progression progression) {

        if (progression.getStatut()
                != StatutProgression.EN_ATTENTE) {

            throw new BusinessException(
                    "La progression doit etre en attente.");
        }
    }
}