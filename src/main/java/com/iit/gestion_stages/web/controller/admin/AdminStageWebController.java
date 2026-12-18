package com.iit.gestion_stages.web.controller.admin;
import java.util.List;

import com.iit.gestion_stages.model.enums.StatutSoutenance;
import com.iit.gestion_stages.web.form.SoutenanceForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.service.IEnseignantService;
import com.iit.gestion_stages.service.IEntrepriseService;
import com.iit.gestion_stages.service.IEtudiantService;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.web.controller.SuiviStageVue;
import com.iit.gestion_stages.web.form.AffectationForm;
import com.iit.gestion_stages.web.form.StageForm;
import com.iit.gestion_stages.web.form.StatutForm;

import jakarta.validation.Valid;

/**
 * Gestion des stages par l'administrateur : liste, creation,
 * modification, suppression, affectation de l'encadrant,
 * changement de statut et detail.
 */
@Controller
@RequestMapping("/admin/stages")
public class AdminStageWebController {

    private static final String VUE_LISTE = "admin/stages/liste";
    private static final String VUE_FORM = "admin/stages/form";
    private static final String VUE_DETAIL = "admin/stages/detail";

    private final IStageService stageService;
    private final IEtudiantService etudiantService;
    private final IEntrepriseService entrepriseService;
    private final IEnseignantService enseignantService;
    private final SuiviStageVue suivi;

    public AdminStageWebController(
            IStageService stageService,
            IEtudiantService etudiantService,
            IEntrepriseService entrepriseService,
            IEnseignantService enseignantService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService) {

        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
        this.enseignantService = enseignantService;
        this.suivi = new SuiviStageVue(stageService, reunionService,
                progressionService, livrableService, observationService);
    }

    // ------------------------------------------------------------
    // Liste et detail
    // ------------------------------------------------------------

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("stages", stageService.findAll());
        return VUE_LISTE;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        remplirDetail(model, id);
        return VUE_DETAIL;
    }

    // ------------------------------------------------------------
    // Creation
    // ------------------------------------------------------------

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("stageForm", new StageForm());
        remplirListes(model, true);
        return VUE_FORM;
    }

    @PostMapping
    public String creer(
            @Valid @ModelAttribute("stageForm") StageForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(null);

        if (form.getEtudiantId() == null) {
            result.rejectValue("etudiantId", "NotNull",
                    "Veuillez choisir un étudiant.");
        }

        if (result.hasErrors()) {
            remplirListes(model, true);
            return VUE_FORM;
        }

        Stage cree;

        try {
            cree = stageService.create(form.versEntite(),
                    form.getEtudiantId(), form.getEntrepriseId());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            remplirListes(model, true);
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "Le stage a été créé avec succès.");
        return "redirect:/admin/stages/" + cree.getId();
    }

    // ------------------------------------------------------------
    // Modification
    // ------------------------------------------------------------

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {

        Stage stage = stageService.findById(id);

        model.addAttribute("stage", stage);
        model.addAttribute("stageForm", StageForm.depuis(stage));
        remplirListes(model, false);
        return VUE_FORM;
    }

    @PostMapping("/{id}")
    public String mettreAJour(
            @PathVariable Long id,
            @Valid @ModelAttribute("stageForm") StageForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(id);

        if (result.hasErrors()) {
            model.addAttribute("stage", stageService.findById(id));
            remplirListes(model, false);
            return VUE_FORM;
        }

        try {
            stageService.update(id, form.versEntite(),
                    form.getEntrepriseId());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            model.addAttribute("stage", stageService.findById(id));
            remplirListes(model, false);
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "Le stage a été modifié avec succès.");
        return "redirect:/admin/stages/" + id;
    }

    // ------------------------------------------------------------
    // Suppression
    // ------------------------------------------------------------

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id,
                            RedirectAttributes redirect) {

        try {
            stageService.delete(id);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/admin/stages/" + id;
        }

        redirect.addFlashAttribute("succes", "Le stage a été supprimé.");
        return "redirect:/admin/stages";
    }

    // ------------------------------------------------------------
    // Affectation de l'encadrant
    // ------------------------------------------------------------

    @PostMapping("/{id}/encadrant")
    public String affecterEncadrant(
            @PathVariable Long id,
            @Valid @ModelAttribute("affectationForm") AffectationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            remplirDetail(model, id);
            return VUE_DETAIL;
        }

        try {
            stageService.affecterEncadrant(id, form.getEnseignantId());
        } catch (BusinessException e) {
            model.addAttribute("erreurAffectation", e.getMessage());
            remplirDetail(model, id);
            return VUE_DETAIL;
        }

        redirect.addFlashAttribute("succes", "L'encadrant a été affecté au stage.");
        return "redirect:/admin/stages/" + id;
    }

    // ------------------------------------------------------------
    // Changement de statut
    // ------------------------------------------------------------

    @PostMapping("/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @Valid @ModelAttribute("statutForm") StatutForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            remplirDetail(model, id);
            return VUE_DETAIL;
        }

        try {

            switch (form.getStatut()) {

                case ANNULE ->
                    stageService.annulerStage(id);

                case INTERROMPU ->
                    stageService.interrompreStage(id);

                default ->
                    throw new BusinessException(
                        "Cette transition est interdite "
                        + "pour l'administrateur.");
            }

        } catch (BusinessException e) {

            model.addAttribute(
                    "erreurStatut", e.getMessage());

            remplirDetail(model, id);

            return VUE_DETAIL;
        }

        redirect.addFlashAttribute(
                "succes",
                "Le statut du stage a ete mis a jour.");

        return "redirect:/admin/stages/" + id;
    }

    // ------------------------------------------------------------
    // Outils
    // ------------------------------------------------------------

    private void remplirListes(Model model, boolean creation) {

        if (creation) {
            model.addAttribute("etudiants", etudiantService.findAll());
        }
        model.addAttribute("entreprises", entrepriseService.findAll());
    }

    private void remplirDetail(Model model, Long id) {

        Stage stage = suivi.remplir(model, id);

        // Liste des enseignants
        model.addAttribute(
                "enseignants",
                enseignantService.findAll());

        // Transitions administratives autorisees
        List<StatutStage> statutsAutorises =
                switch (stage.getStatut()) {

                    case PLANIFIE ->
                        List.of(StatutStage.ANNULE);

                    case EN_COURS ->
                        List.of(StatutStage.INTERROMPU);

                    default ->
                        List.of();
                };

        model.addAttribute(
                "statuts", statutsAutorises);

        // Formulaire d'affectation
        if (!model.containsAttribute("affectationForm")) {

            model.addAttribute(
                "affectationForm",

                new AffectationForm(
                    stage.getEnseignant() != null
                        ? stage.getEnseignant().getId()
                        : null));
        }

        // Formulaire de changement de statut
        if (!model.containsAttribute("statutForm")) {

            model.addAttribute(
                    "statutForm",
                    new StatutForm());
        }

        // Formulaire de soutenance
        if (!model.containsAttribute("soutenanceForm")) {

            model.addAttribute(
                    "soutenanceForm",

                    new SoutenanceForm(
                            stage.getDateSoutenance()));
        }

        // Autoriser l'affectation d'un enseignant
        model.addAttribute(
                "peutAffecterEncadrant",

                stage.getStatut() == StatutStage.PLANIFIE
                && stage.getEnseignant() == null);

        // Autoriser l'annulation du stage
        model.addAttribute(
                "peutAnnulerStage",

                stage.getStatut() == StatutStage.PLANIFIE);

        // Autoriser l'interruption
        model.addAttribute(
                "peutInterrompreStage",

                stage.getStatut() == StatutStage.EN_COURS);

        // Autoriser la programmation de soutenance
        model.addAttribute(
                "peutProgrammerSoutenance",

                stage.getStatut() == StatutStage.TERMINE
                && stage.getStatutSoutenance()
                    != StatutSoutenance.REALISEE);

        // Autoriser l'annulation de soutenance
        model.addAttribute(
                "peutAnnulerSoutenance",

                stage.getStatut() == StatutStage.TERMINE
                && stage.getStatutSoutenance()
                    == StatutSoutenance.PLANIFIEE);

        // Autoriser la confirmation de soutenance
        model.addAttribute(
                "peutConfirmerSoutenance",

                stage.getStatut() == StatutStage.TERMINE
                && stage.getStatutSoutenance()
                    == StatutSoutenance.PLANIFIEE
                && stage.getDateSoutenance() != null
                && !stage.getDateSoutenance()
                    .isAfter(java.time.LocalDateTime.now()));
    }
    
    @PostMapping("/{id}/soutenance/programmer")
    public String programmerSoutenance(

            @PathVariable Long id,

            @Valid @ModelAttribute("soutenanceForm")
            SoutenanceForm form,

            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        // Validation du formulaire
        if (result.hasErrors()) {

            remplirDetail(model, id);

            return VUE_DETAIL;
        }

        try {

            stageService.programmerSoutenance(
                    id,
                    form.getDateSoutenance());

        } catch (BusinessException e) {

            model.addAttribute(
                    "erreurSoutenance", e.getMessage());

            remplirDetail(model, id);

            return VUE_DETAIL;
        }

        redirect.addFlashAttribute(
                "succes",
                "La soutenance a ete programmee avec succes.");

        return "redirect:/admin/stages/" + id;
    }
    @PostMapping("/{id}/soutenance/annuler")
    public String annulerSoutenance(

            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            stageService.annulerSoutenance(id);

            redirect.addFlashAttribute(
                    "succes",
                    "La soutenance a ete annulee.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return "redirect:/admin/stages/" + id;
    }
    
    @PostMapping("/{id}/soutenance/confirmer")
    public String confirmerSoutenance(

            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            stageService.confirmerSoutenance(id);

            redirect.addFlashAttribute(
                    "succes",
                    "La soutenance a ete confirmee.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return "redirect:/admin/stages/" + id;
    }
}
