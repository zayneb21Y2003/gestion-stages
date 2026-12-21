package com.iit.gestion_stages.api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.iit.gestion_stages.api.dto.AffectationRequest;
import com.iit.gestion_stages.api.dto.SoutenanceRequest;
import com.iit.gestion_stages.api.dto.StageDTO;
import com.iit.gestion_stages.api.dto.StageRequest;
import com.iit.gestion_stages.api.dto.SuiviStageDTO;
import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.service.IStageService;

import jakarta.validation.Valid;

/** Administrateur : stages, affectation, cycle de vie, soutenance, statistiques. */
@RestController
@RequestMapping("/api/admin")
public class AdminStageApiController {

    private final IStageService stageService;
    private final SuiviApiHelper suivi;

    public AdminStageApiController(IStageService stageService, SuiviApiHelper suivi) {
        this.stageService = stageService;
        this.suivi = suivi;
    }

    @GetMapping("/statistiques")
    public Map<String, Long> statistiques() {
        return stageService.getStatistiques();
    }

    @GetMapping("/stages")
    public List<StageDTO> stages() {
        return stageService.findAll().stream().map(StageDTO::from).toList();
    }

    /** Dossier complet (réunions, progressions, livrables, observations). */
    @GetMapping("/stages/{id}")
    public SuiviStageDTO stage(@PathVariable Long id) {
        return suivi.suivi(id, StageDTO::from);
    }

    @PostMapping("/stages")
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO creer(@Valid @RequestBody StageRequest req) {
        if (req.etudiantId() == null) {
            throw new BusinessException("Veuillez choisir un étudiant.");
        }
        return StageDTO.from(stageService.create(req.versEntite(),
                req.etudiantId(), req.entrepriseId()));
    }

    @PutMapping("/stages/{id}")
    public StageDTO modifier(@PathVariable Long id, @Valid @RequestBody StageRequest req) {
        return StageDTO.from(stageService.update(id, req.versEntite(), req.entrepriseId()));
    }

    @DeleteMapping("/stages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.delete(id);
    }

    @PostMapping("/stages/{id}/affecter")
    public StageDTO affecter(@PathVariable Long id, @Valid @RequestBody AffectationRequest req) {
        return StageDTO.from(stageService.affecterEncadrant(id, req.enseignantId()));
    }

    @PostMapping("/stages/{id}/annuler")
    public StageDTO annuler(@PathVariable Long id) {
        return StageDTO.from(stageService.annulerStage(id));
    }

    @PostMapping("/stages/{id}/interrompre")
    public StageDTO interrompre(@PathVariable Long id) {
        return StageDTO.from(stageService.interrompreStage(id));
    }

    @PostMapping("/stages/{id}/soutenance")
    public StageDTO programmerSoutenance(@PathVariable Long id,
                                         @Valid @RequestBody SoutenanceRequest req) {
        return StageDTO.from(stageService.programmerSoutenance(id, req.dateSoutenance()));
    }

    @PostMapping("/stages/{id}/soutenance/annuler")
    public StageDTO annulerSoutenance(@PathVariable Long id) {
        return StageDTO.from(stageService.annulerSoutenance(id));
    }

    @PostMapping("/stages/{id}/soutenance/confirmer")
    public StageDTO confirmerSoutenance(@PathVariable Long id) {
        return StageDTO.from(stageService.confirmerSoutenance(id));
    }
}
