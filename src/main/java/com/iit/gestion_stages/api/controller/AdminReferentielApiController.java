package com.iit.gestion_stages.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.iit.gestion_stages.api.dto.*;
import com.iit.gestion_stages.service.IEnseignantService;
import com.iit.gestion_stages.service.IEntrepriseService;
import com.iit.gestion_stages.service.IEtudiantService;

import jakarta.validation.Valid;

/**
 * Administrateur : CRUD des étudiants, enseignants et entreprises.
 * URL protégées par le rôle ADMIN (SecurityConfig : /api/admin/**)
 * et re-vérifiées dans les services (acces.verifierAdmin()).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminReferentielApiController {

    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;
    private final IEntrepriseService entrepriseService;

    public AdminReferentielApiController(IEtudiantService etudiantService,
                                         IEnseignantService enseignantService,
                                         IEntrepriseService entrepriseService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    // ---------------- Étudiants ----------------

    @GetMapping("/etudiants")
    public List<EtudiantDTO> etudiants() {
        return etudiantService.findAll().stream().map(EtudiantDTO::from).toList();
    }

    @GetMapping("/etudiants/{id}")
    public EtudiantDTO etudiant(@PathVariable Long id) {
        return EtudiantDTO.from(etudiantService.findById(id));
    }

    @PostMapping("/etudiants")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO creerEtudiant(@Valid @RequestBody EtudiantRequest req) {
        return EtudiantDTO.from(etudiantService.create(req.versEntite()));
    }

    @PutMapping("/etudiants/{id}")
    public EtudiantDTO modifierEtudiant(@PathVariable Long id,
                                        @Valid @RequestBody EtudiantRequest req) {
        return EtudiantDTO.from(etudiantService.update(id, req.versEntite()));
    }

    @DeleteMapping("/etudiants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtudiant(@PathVariable Long id) {
        etudiantService.delete(id);
    }

    // ---------------- Enseignants ----------------

    @GetMapping("/enseignants")
    public List<EnseignantDTO> enseignants() {
        return enseignantService.findAll().stream().map(EnseignantDTO::from).toList();
    }

    @GetMapping("/enseignants/{id}")
    public EnseignantDTO enseignant(@PathVariable Long id) {
        return EnseignantDTO.from(enseignantService.findById(id));
    }

    @PostMapping("/enseignants")
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO creerEnseignant(@Valid @RequestBody EnseignantRequest req) {
        return EnseignantDTO.from(enseignantService.create(req.versEntite()));
    }

    @PutMapping("/enseignants/{id}")
    public EnseignantDTO modifierEnseignant(@PathVariable Long id,
                                            @Valid @RequestBody EnseignantRequest req) {
        return EnseignantDTO.from(enseignantService.update(id, req.versEntite()));
    }

    @DeleteMapping("/enseignants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEnseignant(@PathVariable Long id) {
        enseignantService.delete(id);
    }

    // ---------------- Entreprises ----------------

    @GetMapping("/entreprises")
    public List<EntrepriseDTO> entreprises() {
        return entrepriseService.findAll().stream().map(EntrepriseDTO::from).toList();
    }

    @GetMapping("/entreprises/{id}")
    public EntrepriseDTO entreprise(@PathVariable Long id) {
        return EntrepriseDTO.from(entrepriseService.findById(id));
    }

    @PostMapping("/entreprises")
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO creerEntreprise(@Valid @RequestBody EntrepriseRequest req) {
        return EntrepriseDTO.from(entrepriseService.create(req.versEntite()));
    }

    @PutMapping("/entreprises/{id}")
    public EntrepriseDTO modifierEntreprise(@PathVariable Long id,
                                            @Valid @RequestBody EntrepriseRequest req) {
        return EntrepriseDTO.from(entrepriseService.update(id, req.versEntite()));
    }

    @DeleteMapping("/entreprises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEntreprise(@PathVariable Long id) {
        entrepriseService.delete(id);
    }
}
