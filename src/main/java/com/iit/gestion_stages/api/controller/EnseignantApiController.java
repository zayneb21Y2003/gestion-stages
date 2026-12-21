package com.iit.gestion_stages.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.iit.gestion_stages.api.dto.*;
import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.service.IUtilisateurService;

import jakarta.validation.Valid;

/**
 * Enseignant encadrant. L'id de l'enseignant n'est jamais lu dans l'URL :
 * il vient de la session (utilisateur connecté).
 */
@RestController
@RequestMapping("/api/enseignant")
public class EnseignantApiController {

    private final IStageService stageService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;
    private final IObservationService observationService;
    private final IUtilisateurService utilisateurService;
    private final SuiviApiHelper suivi;

    public EnseignantApiController(IStageService stageService,
                                   IReunionService reunionService,
                                   IProgressionService progressionService,
                                   IObservationService observationService,
                                   IUtilisateurService utilisateurService,
                                   SuiviApiHelper suivi) {
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.progressionService = progressionService;
        this.observationService = observationService;
        this.utilisateurService = utilisateurService;
        this.suivi = suivi;
    }

    // ---------------- Stages ----------------

    /** Stages affectés (acceptés ou en attente de réponse). */
    @GetMapping("/stages")
    public List<StageDTO> mesStages() {
        Long moi = utilisateurService.getUtilisateurConnecte().getId();
        return stageService.findByEnseignant(moi).stream().map(StageDTO::from).toList();
    }

    @GetMapping("/stages/{id}")
    public SuiviStageDTO stage(@PathVariable Long id) {
        return suivi.suivi(id, StageDTO::from);
    }

    @PostMapping("/stages/{id}/accepter")
    public StageDTO accepter(@PathVariable Long id) {
        return StageDTO.from(stageService.accepterEncadrement(id));
    }

    @PostMapping("/stages/{id}/refuser")
    public StageDTO refuser(@PathVariable Long id) {
        return StageDTO.from(stageService.refuserEncadrement(id));
    }

    /** Termine le stage (toutes les progressions doivent être validées). */
    @PostMapping("/stages/{id}/terminer")
    public StageDTO terminer(@PathVariable Long id) {
        return StageDTO.from(stageService.validerStage(id));
    }

    // ---------------- Réunions ----------------

    @PostMapping("/stages/{id}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO creerReunion(@PathVariable Long id,
                                   @Valid @RequestBody ReunionRequest req) {
        return ReunionDTO.from(reunionService.create(id, req.versEntite()));
    }

    @PutMapping("/stages/{id}/reunions/{reunionId}")
    public ReunionDTO modifierReunion(@PathVariable Long id, @PathVariable Long reunionId,
                                      @Valid @RequestBody ReunionRequest req) {
        suivi.reunionDuStage(id, reunionId);
        return ReunionDTO.from(reunionService.update(reunionId, req.versEntite()));
    }

    @DeleteMapping("/stages/{id}/reunions/{reunionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId) {
        suivi.reunionDuStage(id, reunionId);
        reunionService.delete(reunionId);
    }

    // ---------------- Progressions ----------------

    @PostMapping("/stages/{id}/progressions/{progressionId}/valider")
    public ProgressionDTO validerProgression(@PathVariable Long id,
                                             @PathVariable Long progressionId) {
        suivi.progressionDuStage(id, progressionId);
        return ProgressionDTO.from(progressionService.valider(progressionId));
    }

    @PostMapping("/stages/{id}/progressions/{progressionId}/corriger")
    public ProgressionDTO demanderCorrection(@PathVariable Long id,
                                             @PathVariable Long progressionId) {
        suivi.progressionDuStage(id, progressionId);
        return ProgressionDTO.from(progressionService.demanderCorrection(progressionId));
    }

    // ---------------- Observations ----------------

    @PostMapping("/stages/{id}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO ajouterObservation(@PathVariable Long id,
                                             @Valid @RequestBody ObservationRequest req) {

        if (req.livrableId() != null && req.progressionId() != null) {
            throw new BusinessException(
                    "Une observation cible une progression OU un livrable, pas les deux.");
        }

        if (req.livrableId() != null) {
            suivi.livrableDuStage(id, req.livrableId());
            return ObservationDTO.from(
                    observationService.ajouterSurLivrable(req.livrableId(), req.contenu()));
        }

        if (req.progressionId() != null) {
            suivi.progressionDuStage(id, req.progressionId());
            return ObservationDTO.from(
                    observationService.ajouterSurProgression(req.progressionId(), req.contenu()));
        }

        return ObservationDTO.from(observationService.ajouterGenerale(id, req.contenu()));
    }
}
