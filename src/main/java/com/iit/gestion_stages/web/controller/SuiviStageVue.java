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
 * Prepare les donnees d'affichage du suivi d'un stage (reunions,
 * progressions, livrables, observations). Utilise par les pages de
 * detail admin, enseignant et etudiant.
 *
 * Ce n'est pas un bean Spring : chaque controleur l'instancie avec
 * ses propres services. Les controles d'acces restent dans les services.
 */
public final class SuiviStageVue {

    private final IStageService stageService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;
    private final ILivrableService livrableService;
    private final IObservationService observationService;

    public SuiviStageVue(IStageService stageService,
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

    /** Ajoute au modele toutes les donnees de suivi du stage. */
    public Stage remplir(Model model, Long stageId) {

        Stage stage = stageService.findById(stageId);

        List<Reunion> reunions = reunionService.findByStage(stageId)
                .stream()
                .sorted(Comparator.comparing(Reunion::getDateHeure,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        List<Progression> progressions =
                progressionService.findByStage(stageId);

        List<Livrable> livrables = livrableService.findByStage(stageId);

        Map<Long, List<Observation>> observationsParProgression =
                new LinkedHashMap<>();
        Map<Long, List<Livrable>> livrablesParProgression =
                new LinkedHashMap<>();

        for (Progression progression : progressions) {

            observationsParProgression.put(progression.getId(),
                    observationService.findDirectesByProgression(
                            progression.getId()));

            livrablesParProgression.put(progression.getId(),
                    livrables.stream()
                        .filter(l -> l.getProgression() != null
                            && Objects.equals(
                                l.getProgression().getId(),
                                progression.getId()))
                        .toList());
        }

        Map<Long, List<Observation>> observationsParLivrable =
                new LinkedHashMap<>();

        for (Livrable livrable : livrables) {
            observationsParLivrable.put(livrable.getId(),
                    observationService.findByLivrable(livrable.getId()));
        }

        model.addAttribute("stage", stage);
        model.addAttribute("reunions", reunions);
        model.addAttribute("progressions", progressions);
        model.addAttribute("livrables", livrables);
        model.addAttribute("livrablesParProgression", livrablesParProgression);
        model.addAttribute("observationsGenerales",
                observationService.findGeneralesByStage(stageId));
        model.addAttribute("observationsParProgression",
                observationsParProgression);
        model.addAttribute("observationsParLivrable",
                observationsParLivrable);

        return stage;
    }

    public Reunion trouverReunion(Long stageId, Long reunionId) {

        return reunionService.findByStage(stageId).stream()
                .filter(r -> Objects.equals(r.getId(), reunionId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réunion introuvable : " + reunionId));
    }

    public Progression trouverProgression(Long stageId,
                                          Long progressionId) {

        return progressionService.findByStage(stageId).stream()
                .filter(p -> Objects.equals(p.getId(), progressionId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Progression introuvable : " + progressionId));
    }

    public Livrable trouverLivrable(Long stageId, Long livrableId) {

        return livrableService.findByStage(stageId).stream()
                .filter(l -> Objects.equals(l.getId(), livrableId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Livrable introuvable : " + livrableId));
    }

    public List<Progression> progressions(Long stageId) {
        return progressionService.findByStage(stageId);
    }
}
