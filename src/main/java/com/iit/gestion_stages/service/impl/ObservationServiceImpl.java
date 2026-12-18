package com.iit.gestion_stages.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.*;

@Service
@Transactional
public class ObservationServiceImpl implements IObservationService {

    private final ObservationRepository observationRepos;

    private final LivrableRepository livrableRepos;

    private final ProgressionRepository progressionRepos;

    private final IStageService stageService;

    private final ControleAcces acces;

    public ObservationServiceImpl(
            ObservationRepository observationRepos,
            LivrableRepository livrableRepos,
            ProgressionRepository progressionRepos,
            IStageService stageService,
            ControleAcces acces) {

        this.observationRepos = observationRepos;
        this.livrableRepos = livrableRepos;
        this.progressionRepos = progressionRepos;
        this.stageService = stageService;
        this.acces = acces;
    }

    // 1. Toutes les observations du stage

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findByStage(Long stageId) {

        stageService.findById(stageId);

        return observationRepos.findByStageId(stageId);
    }

    // 2. Observations generales uniquement

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findGeneralesByStage(
            Long stageId) {

        stageService.findById(stageId);

        return observationRepos
            .findByStageIdAndLivrableIsNullAndProgressionIsNull(
                    stageId);
    }

    // 3. Observations directes d'un livrable

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findByLivrable(
            Long livrableId) {

        Livrable livrable = trouverLivrable(livrableId);

        acces.verifierConsultationStage(
                livrable.getStage());

        return observationRepos
                .findByLivrableId(livrableId);
    }

    // 4. Observations directes d'une progression

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findDirectesByProgression(
            Long progressionId) {

        Progression progression =
                trouverProgression(progressionId);

        acces.verifierConsultationStage(
                progression.getStage());

        return observationRepos
                .findByProgressionId(progressionId);
    }

    // 5. Toutes les observations d'une progression

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findToutesByProgression(
            Long progressionId) {

        Progression progression =
                trouverProgression(progressionId);

        acces.verifierConsultationStage(
                progression.getStage());

        // Observations directes de la progression

        List<Observation> observations =
                new ArrayList<>(
                    observationRepos
                        .findByProgressionId(progressionId)
                );

        // Observations des livrables associes

        observations.addAll(
                observationRepos
                    .findByLivrable_Progression_Id(
                            progressionId)
        );

        // Trier de la plus recente a la plus ancienne

        observations.sort(
                Comparator.comparing(
                    Observation::getDateCreation
                ).reversed()
        );

        return observations;
    }

    // 6. Toutes les observations d'un livrable

    @Override
    @Transactional(readOnly = true)
    public List<Observation> findToutesByLivrable(
            Long livrableId) {

        Livrable livrable = trouverLivrable(livrableId);

        acces.verifierConsultationStage(
                livrable.getStage());

        // Observations directes du livrable

        List<Observation> observations =
                new ArrayList<>(
                    observationRepos
                        .findByLivrableId(livrableId)
                );

        // Observations directes de sa progression

        if (livrable.getProgression() != null) {

            Long progressionId =
                    livrable.getProgression().getId();

            observations.addAll(
                    observationRepos
                        .findByProgressionId(progressionId)
            );
        }

        observations.sort(
                Comparator.comparing(
                    Observation::getDateCreation
                ).reversed()
        );

        return observations;
    }

    // 7. Ajouter une observation generale

    @Override
    public Observation ajouterGenerale(
            Long stageId, String contenu) {

        Stage stage = stageService.findById(stageId);

        Enseignant enseignant =
                acces.verifierEnseignant(stage);
        ReglesSuiviStage.verifierObservationAutorisee(stage);
        verifierContenu(contenu);

        Observation observation = new Observation(
                contenu.trim(),
                stage,
                enseignant
        );

        return observationRepos.save(observation);
    }

    // 8. Ajouter une observation sur un livrable

    @Override
    public Observation ajouterSurLivrable(
            Long livrableId, String contenu) {

        Livrable livrable =
                trouverLivrable(livrableId);

        Enseignant enseignant =
                acces.verifierEnseignant(
                        livrable.getStage());
        ReglesSuiviStage.verifierObservationAutorisee(
                livrable.getStage());
        verifierContenu(contenu);

        Observation observation = new Observation(
                contenu.trim(),
                livrable,
                enseignant
        );

        return observationRepos.save(observation);
    }

    // 9. Ajouter une observation sur une progression

    @Override
    public Observation ajouterSurProgression(
            Long progressionId, String contenu) {

        Progression progression =
                trouverProgression(progressionId);

        Enseignant enseignant =
                acces.verifierEnseignant(
                        progression.getStage());
        ReglesSuiviStage.verifierObservationAutorisee(
                progression.getStage());
        verifierContenu(contenu);

        // Aucun controle sur le statut de progression

        Observation observation = new Observation(
                contenu.trim(),
                progression,
                enseignant
        );

        return observationRepos.save(observation);
    }

    // Rechercher un livrable

    private Livrable trouverLivrable(Long id) {

        return livrableRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Livrable introuvable : " + id));
    }

    // Rechercher une progression

    private Progression trouverProgression(Long id) {

        return progressionRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Progression introuvable : " + id));
    }

    // Validation du contenu

    private void verifierContenu(String contenu) {

        ValidationMetier.obligatoire(
                contenu, "Observation");

        if (contenu.trim().length() > 3000) {

            throw new BusinessException(
                "L'observation ne doit pas depasser "
                + "3000 caracteres.");
        }
    }
}