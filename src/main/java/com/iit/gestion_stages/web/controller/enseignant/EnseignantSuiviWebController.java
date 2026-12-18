package com.iit.gestion_stages.web.controller.enseignant;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.web.controller.SuiviStageVue;
import com.iit.gestion_stages.web.form.ObservationForm;
import com.iit.gestion_stages.web.form.ReunionForm;

import jakarta.validation.Valid;

/**
 * Actions de suivi de l'enseignant sur un stage : reunions,
 * validation des progressions et observations.
 * Les droits (encadrant du stage) sont verifies par les services.
 */
@Controller
@RequestMapping("/enseignant/stages/{stageId}")
public class EnseignantSuiviWebController {

    private static final String VUE_REUNION = "enseignant/reunion-form";
    private static final String VUE_OBSERVATION = "enseignant/observation-form";

    private final IStageService stageService;
    private final IReunionService reunionService;
    private final IProgressionService progressionService;
    private final IObservationService observationService;
    private final SuiviStageVue suivi;
    
    @PostMapping("/refuser")
    public String refuserEncadrement(

            @PathVariable Long stageId,
            RedirectAttributes redirect) {

        try {

            stageService.refuserEncadrement(stageId);

            redirect.addFlashAttribute(
                    "succes",
                    "Vous avez refuse l'encadrement du stage.");

            return "redirect:/enseignant/dashboard";

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());

            return "redirect:/enseignant/stages/" + stageId;
        }
    }
    @PostMapping("/accepter")
    public String accepterEncadrement(

            @PathVariable Long stageId,
            RedirectAttributes redirect) {

        try {

            stageService.accepterEncadrement(stageId);

            redirect.addFlashAttribute(
                    "succes",
                    "Vous avez accepte l'encadrement du stage.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return "redirect:/enseignant/stages/" + stageId;
    }
    @PostMapping("/valider")
    public String validerStage(

            @PathVariable Long stageId,
            RedirectAttributes redirect) {

        try {

            stageService.validerStage(stageId);

            redirect.addFlashAttribute(
                    "succes",
                    "Le stage a ete valide avec succes.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return "redirect:/enseignant/stages/" + stageId;
    }
    public EnseignantSuiviWebController(
            IStageService stageService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService) {

        this.stageService = stageService;
        this.reunionService = reunionService;
        this.progressionService = progressionService;
        this.observationService = observationService;
        this.suivi = new SuiviStageVue(stageService, reunionService,
                progressionService, livrableService, observationService);
    }

    // ------------------------------------------------------------
    // Reunions de suivi
    // ------------------------------------------------------------

    @GetMapping("/reunions/nouvelle")
    public String nouvelleReunion(@PathVariable Long stageId, Model model) {

        model.addAttribute("stage", stageService.findById(stageId));
        model.addAttribute("reunionForm", new ReunionForm());
        return VUE_REUNION;
    }

    @PostMapping("/reunions")
    public String creerReunion(
            @PathVariable Long stageId,
            @Valid @ModelAttribute("reunionForm") ReunionForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(null);

        if (result.hasErrors()) {
            model.addAttribute("stage", stageService.findById(stageId));
            return VUE_REUNION;
        }

        try {
            reunionService.create(stageId, form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            model.addAttribute("stage", stageService.findById(stageId));
            return VUE_REUNION;
        }

        redirect.addFlashAttribute("succes", "La réunion a été planifiée.");
        return retourStage(stageId, "reunions");
    }

    @GetMapping("/reunions/{reunionId}/modifier")
    public String modifierReunion(@PathVariable Long stageId,
                                  @PathVariable Long reunionId,
                                  Model model) {

        model.addAttribute("stage", stageService.findById(stageId));
        model.addAttribute("reunionForm",
                ReunionForm.depuis(suivi.trouverReunion(stageId, reunionId)));
        return VUE_REUNION;
    }

    @PostMapping("/reunions/{reunionId}")
    public String mettreAJourReunion(
            @PathVariable Long stageId,
            @PathVariable Long reunionId,
            @Valid @ModelAttribute("reunionForm") ReunionForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(reunionId);

        if (result.hasErrors()) {
            model.addAttribute("stage", stageService.findById(stageId));
            return VUE_REUNION;
        }

        try {
            // Verifie aussi que la reunion appartient bien a ce stage
            suivi.trouverReunion(stageId, reunionId);
            reunionService.update(reunionId, form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            model.addAttribute("stage", stageService.findById(stageId));
            return VUE_REUNION;
        }

        redirect.addFlashAttribute("succes", "La réunion a été modifiée.");
        return retourStage(stageId, "reunions");
    }

    @PostMapping("/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long stageId,
                                   @PathVariable Long reunionId,
                                   RedirectAttributes redirect) {

        try {
            suivi.trouverReunion(stageId, reunionId);
            reunionService.delete(reunionId);
            redirect.addFlashAttribute("succes", "La réunion a été supprimée.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return retourStage(stageId, "reunions");
    }

    // ------------------------------------------------------------
    // Progressions
    // ------------------------------------------------------------

    @PostMapping("/progressions/{progressionId}/valider")
    public String validerProgression(

            @PathVariable Long stageId,
            @PathVariable Long progressionId,
            RedirectAttributes redirect) {

        try {

            // Verifier l'appartenance au stage
            suivi.trouverProgression(stageId, progressionId);

            progressionService.valider(progressionId);

            redirect.addFlashAttribute(
                    "succes",
                    "L'etape a ete validee.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return retourStage(stageId, "progressions");
    }
    // ------------------------------------------------------------
    // Observations (generale, sur progression, sur livrable)
    // ------------------------------------------------------------

    @GetMapping("/observations/nouvelle")
    public String nouvelleObservation(
            @PathVariable Long stageId,
            @RequestParam(required = false) Long progressionId,
            @RequestParam(required = false) Long livrableId,
            Model model) {

        ObservationForm form = new ObservationForm();
        form.setProgressionId(progressionId);
        form.setLivrableId(livrableId);

        model.addAttribute("observationForm", form);
        preparerObservation(model, stageId, form);
        return VUE_OBSERVATION;
    }

    @PostMapping("/observations")
    public String ajouterObservation(
            @PathVariable Long stageId,
            @Valid @ModelAttribute("observationForm") ObservationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            preparerObservation(model, stageId, form);
            return VUE_OBSERVATION;
        }

        String ancre;

        try {
            if (form.getLivrableId() != null) {
                suivi.trouverLivrable(stageId, form.getLivrableId());
                observationService.ajouterSurLivrable(
                        form.getLivrableId(), form.getContenu());
                ancre = "livrables";

            } else if (form.getProgressionId() != null) {
                suivi.trouverProgression(stageId, form.getProgressionId());
                observationService.ajouterSurProgression(
                        form.getProgressionId(), form.getContenu());
                ancre = "progressions";

            } else {
                observationService.ajouterGenerale(
                        stageId, form.getContenu());
                ancre = "observations";
            }
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            preparerObservation(model, stageId, form);
            return VUE_OBSERVATION;
        }

        redirect.addFlashAttribute("succes", "L'observation a été ajoutée.");
        return retourStage(stageId, ancre);
    }

    // ------------------------------------------------------------
    // Outils
    // ------------------------------------------------------------

    private void preparerObservation(Model model, Long stageId,
                                     ObservationForm form) {

        model.addAttribute("stage", stageService.findById(stageId));

        if (form.getLivrableId() != null) {
            model.addAttribute("livrableCible",
                    suivi.trouverLivrable(stageId, form.getLivrableId()));
        } else if (form.getProgressionId() != null) {
            model.addAttribute("progressionCible",
                    suivi.trouverProgression(stageId, form.getProgressionId()));
        }
    }

    private static String retourStage(Long stageId, String ancre) {
        return "redirect:/enseignant/stages/" + stageId + "#" + ancre;
    }
    
    @PostMapping("/progressions/{progressionId}/corriger")
    public String demanderCorrection(

            @PathVariable Long stageId,
            @PathVariable Long progressionId,
            RedirectAttributes redirect) {

        try {

            // Verifier que la progression appartient au stage
            suivi.trouverProgression(stageId, progressionId);

            // Appeler le service metier
            progressionService.demanderCorrection(progressionId);

            redirect.addFlashAttribute(
                    "succes",
                    "Une correction a ete demandee a l'etudiant.");

        } catch (BusinessException e) {

            redirect.addFlashAttribute(
                    "erreur", e.getMessage());
        }

        return retourStage(stageId, "progressions");
    }
}
