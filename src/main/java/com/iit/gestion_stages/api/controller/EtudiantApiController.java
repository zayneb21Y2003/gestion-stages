package com.iit.gestion_stages.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.iit.gestion_stages.api.dto.*;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.service.IUtilisateurService;

import jakarta.validation.Valid;

/**
 * Étudiant stagiaire. Il ne voit que SES stages (vérifié par les services),
 * et l'encadrant provisoire lui est masqué (StageDTO.pourEtudiant).
 */
@RestController
@RequestMapping("/api/etudiant")
public class EtudiantApiController {

    private final IStageService stageService;
    private final IProgressionService progressionService;
    private final ILivrableService livrableService;
    private final IUtilisateurService utilisateurService;
    private final SuiviApiHelper suivi;

    public EtudiantApiController(IStageService stageService,
                                 IProgressionService progressionService,
                                 ILivrableService livrableService,
                                 IUtilisateurService utilisateurService,
                                 SuiviApiHelper suivi) {
        this.stageService = stageService;
        this.progressionService = progressionService;
        this.livrableService = livrableService;
        this.utilisateurService = utilisateurService;
        this.suivi = suivi;
    }

    @GetMapping("/stages")
    public List<StageDTO> mesStages() {
        Long moi = utilisateurService.getUtilisateurConnecte().getId();
        return stageService.findByEtudiant(moi).stream().map(StageDTO::pourEtudiant).toList();
    }

    @GetMapping("/stages/{id}")
    public SuiviStageDTO stage(@PathVariable Long id) {
        return suivi.suivi(id, StageDTO::pourEtudiant);
    }

    // ---------------- Progressions ----------------

    @PostMapping("/stages/{id}/progressions")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgressionDTO declarer(@PathVariable Long id,
                                   @Valid @RequestBody ProgressionRequest req) {
        return ProgressionDTO.from(progressionService.declarer(id, req.versEntite()));
    }

    @PutMapping("/stages/{id}/progressions/{progressionId}")
    public ProgressionDTO modifier(@PathVariable Long id, @PathVariable Long progressionId,
                                   @Valid @RequestBody ProgressionRequest req) {
        suivi.progressionDuStage(id, progressionId);
        return ProgressionDTO.from(progressionService.modifier(progressionId, req.versEntite()));
    }

    // ---------------- Livrables ----------------

    @PostMapping("/stages/{id}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO deposer(@PathVariable Long id,
                               @Valid @RequestBody LivrableRequest req) {
        if (req.progressionId() != null) {
            suivi.progressionDuStage(id, req.progressionId());
        }
        return LivrableDTO.from(
                livrableService.deposer(id, req.progressionId(), req.versEntite()));
    }

    /** Rattacher un livrable déjà déposé à une progression. */
    @PutMapping("/stages/{id}/livrables/{livrableId}/progression/{progressionId}")
    public LivrableDTO associer(@PathVariable Long id, @PathVariable Long livrableId,
                                @PathVariable Long progressionId) {
        suivi.livrableDuStage(id, livrableId);
        suivi.progressionDuStage(id, progressionId);
        return LivrableDTO.from(livrableService.associerProgression(livrableId, progressionId));
    }
}
