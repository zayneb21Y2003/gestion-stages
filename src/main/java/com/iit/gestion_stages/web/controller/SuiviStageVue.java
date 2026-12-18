package com.iit.gestion_stages.web.controller;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.ui.Model;

import com.iit.gestion_stages.exception.ResourceNotFoundException;
import com.iit.gestion_stages.model.Livrable;
import com.iit.gestion_stages.model.Observation;
import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.Reunion;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;

/**
 * Preparation des informations de suivi destinees
 * aux vues Thymeleaf.
 *
 * Les regles metier et les controles d'acces
 * restent dans les services.
 */
public final class SuiviStageVue {

    private final IStageService stageService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;
    private final ILivrableService livrableService;
    private final IObservationService observationService;

    // Constructeur

    public SuiviStageVue(

            IStageService stageService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService) {

        this.stageService = stageService;
        this.reunionService = reunionService;
        this.progressionService = progressionService;
        this.livrableService = livrableService;
        this.observationService = observationService;
    }

    // ---------------------------------------------------------
    // Preparation des donnees de suivi
    // ---------------------------------------------------------

    public Stage remplir(Model model, Long stageId) {

        Stage stage = stageService.findById(stageId);

        // 1. Recuperer et trier les reunions

        List<Reunion> reunions =
                reunionService.findByStage(stageId)

                    .stream()

                    .sorted(Comparator.comparing(
                            Reunion::getDateHeure,
                            Comparator.nullsLast(
                                Comparator.naturalOrder())))

                    .toList();

        // 2. Recuperer les progressions et les livrables

        List<Progression> progressions =
                progressionService.findByStage(stageId);

        List<Livrable> livrables =
                livrableService.findByStage(stageId);

        // 3. Initialiser les structures d'affichage

        Map<Long, List<Observation>>
                observationsParProgression =
                    new LinkedHashMap<>();

        Map<Long, List<Livrable>>
                livrablesParProgression =
                    new LinkedHashMap<>();

        Map<Long, List<Observation>>
                observationsParLivrable =
                    new LinkedHashMap<>();

        Map<Long, List<Observation>>
                observationsLieesParProgression =
                    new LinkedHashMap<>();

        Map<Long, List<Observation>>
                observationsLieesParLivrable =
                    new LinkedHashMap<>();

        // -----------------------------------------------------
        // 4. Organiser les observations des livrables
        // -----------------------------------------------------

        for (Livrable livrable : livrables) {

            Long livrableId = livrable.getId();

            // Observations directes du livrable

            observationsParLivrable.put(

                    livrableId,

                    observationService.findByLivrable(
                            livrableId));

            // Observations directes du livrable
            // et observations de sa progression

            observationsLieesParLivrable.put(

                    livrableId,

                    observationService.findToutesByLivrable(
                            livrableId));
        }

        // -----------------------------------------------------
        // 5. Organiser les informations des progressions
        // -----------------------------------------------------

        for (Progression progression : progressions) {

            Long progressionId = progression.getId();

            // Observations directes de la progression

            observationsParProgression.put(

                    progressionId,

                    observationService
                        .findDirectesByProgression(
                            progressionId));

            // Livrables associes a cette progression

            List<Livrable> livrablesAssocies =
                    livrables.stream()

                        .filter(livrable ->
                            livrable.getProgression() != null

                            && Objects.equals(
                                livrable.getProgression()
                                        .getId(),
                                progressionId))

                        .toList();

            livrablesParProgression.put(
                    progressionId,
                    livrablesAssocies);

            // Observations de la progression
            // et de tous ses livrables

            observationsLieesParProgression.put(

                    progressionId,

                    observationService
                        .findToutesByProgression(
                            progressionId));
        }

        // -----------------------------------------------------
        // 6. Transmettre les donnees au template
        // -----------------------------------------------------

        model.addAttribute("stage", stage);

        model.addAttribute("reunions", reunions);

        model.addAttribute("progressions", progressions);

        model.addAttribute("livrables", livrables);

        model.addAttribute(
                "livrablesParProgression",
                livrablesParProgression);

        model.addAttribute(
                "observationsGenerales",

                observationService.findGeneralesByStage(
                        stageId));

        model.addAttribute(
                "observationsParProgression",
                observationsParProgression);

        model.addAttribute(
                "observationsParLivrable",
                observationsParLivrable);

        model.addAttribute(
                "observationsLieesParProgression",
                observationsLieesParProgression);

        model.addAttribute(
                "observationsLieesParLivrable",
                observationsLieesParLivrable);

        return stage;
    }

    // ---------------------------------------------------------
    // Rechercher une reunion appartenant au stage
    // ---------------------------------------------------------

    public Reunion trouverReunion(
            Long stageId, Long reunionId) {

        return reunionService.findByStage(stageId)

                .stream()

                .filter(reunion ->
                        Objects.equals(
                            reunion.getId(), reunionId))

                .findFirst()

                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Reunion introuvable : " + reunionId));
    }

    // ---------------------------------------------------------
    // Rechercher une progression appartenant au stage
    // ---------------------------------------------------------

    public Progression trouverProgression(
            Long stageId, Long progressionId) {

        return progressionService.findByStage(stageId)

                .stream()

                .filter(progression ->
                        Objects.equals(
                            progression.getId(),
                            progressionId))

                .findFirst()

                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Progression introuvable : "
                        + progressionId));
    }

    // ---------------------------------------------------------
    // Rechercher un livrable appartenant au stage
    // ---------------------------------------------------------

    public Livrable trouverLivrable(
            Long stageId, Long livrableId) {

        return livrableService.findByStage(stageId)

                .stream()

                .filter(livrable ->
                        Objects.equals(
                            livrable.getId(),
                            livrableId))

                .findFirst()

                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Livrable introuvable : " + livrableId));
    }

    // ---------------------------------------------------------
    // Recuperer les progressions d'un stage
    // ---------------------------------------------------------

    public List<Progression> progressions(Long stageId) {

        return progressionService.findByStage(stageId);
    }
}