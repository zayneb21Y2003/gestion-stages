package com.iit.gestion_stages.api.controller;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Component;

import com.iit.gestion_stages.api.dto.LivrableDTO;
import com.iit.gestion_stages.api.dto.ObservationDTO;
import com.iit.gestion_stages.api.dto.ProgressionDTO;
import com.iit.gestion_stages.api.dto.ReunionDTO;
import com.iit.gestion_stages.api.dto.StageDTO;
import com.iit.gestion_stages.api.dto.SuiviStageDTO;
import com.iit.gestion_stages.exception.ResourceNotFoundException;
import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.model.Livrable;
import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.Reunion;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;

/**
 * Code commun aux trois contrôleurs REST :
 *  - construire le dossier complet d'un stage (SuiviStageDTO) ;
 *  - vérifier qu'un élément de l'URL (progression, livrable, réunion)
 *    appartient bien au stage de l'URL.
 * Les droits (qui peut voir quoi) restent vérifiés par les services.
 */
@Component
public class SuiviApiHelper {

    private final IStageService stageService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;
    private final ILivrableService livrableService;
    private final IObservationService observationService;
    private final ControleAcces controleAcces;

    public SuiviApiHelper(IStageService stageService,
                          IReunionService reunionService,
                          IProgressionService progressionService,
                          ILivrableService livrableService,
                          IObservationService observationService,
                          ControleAcces controleAcces) {
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.progressionService = progressionService;
        this.livrableService = livrableService;
        this.observationService = observationService;
        this.controleAcces = controleAcces;
    }

    /** Dossier complet. "versDto" choisit la vue du stage (complète ou étudiant). */
    public SuiviStageDTO suivi(Long stageId, Function<Stage, StageDTO> versDto) {

        Stage stage = stageService.findById(stageId); // contrôle d'accès inclus

        boolean admin = controleAcces.utilisateurConnecte() instanceof Administrateur;
        boolean accessible = admin
                || stage.getStatut() == StatutStage.EN_COURS
                || stage.getStatut() == StatutStage.TERMINE
                || stage.getStatut() == StatutStage.INTERROMPU;

        if (!accessible) {
            return new SuiviStageDTO(versDto.apply(stage), false,
                    List.of(), List.of(), List.of(), List.of());
        }

        List<ReunionDTO> reunions = reunionService.findByStage(stageId).stream()
                .sorted(Comparator.comparing(Reunion::getDateHeure,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(ReunionDTO::from).toList();

        List<ProgressionDTO> progressions = progressionService.findByStage(stageId)
                .stream().map(ProgressionDTO::from).toList();

        List<LivrableDTO> livrables = livrableService.findByStage(stageId)
                .stream().map(LivrableDTO::from).toList();

        List<ObservationDTO> observations = observationService.findByStage(stageId)
                .stream().map(ObservationDTO::from).toList();

        return new SuiviStageDTO(versDto.apply(stage), true,
                reunions, progressions, livrables, observations);
    }

    public Progression progressionDuStage(Long stageId, Long progressionId) {
        return progressionService.findByStage(stageId).stream()
                .filter(p -> p.getId().equals(progressionId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Progression introuvable dans ce stage : " + progressionId));
    }

    public Livrable livrableDuStage(Long stageId, Long livrableId) {
        return livrableService.findByStage(stageId).stream()
                .filter(l -> l.getId().equals(livrableId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Livrable introuvable dans ce stage : " + livrableId));
    }

    public Reunion reunionDuStage(Long stageId, Long reunionId) {
        return reunionService.findByStage(stageId).stream()
                .filter(r -> r.getId().equals(reunionId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réunion introuvable dans ce stage : " + reunionId));
    }
}
