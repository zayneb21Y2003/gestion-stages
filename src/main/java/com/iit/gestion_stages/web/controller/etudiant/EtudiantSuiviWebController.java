package com.iit.gestion_stages.web.controller.etudiant;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.web.view.StageEtudiantVue;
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
import com.iit.gestion_stages.web.form.LivrableForm;
import com.iit.gestion_stages.web.form.ProgressionForm;

import jakarta.validation.Valid;

/**
 * Actions de l'etudiant sur son stage : declarer / modifier une
 * progression, deposer un livrable, associer un livrable a une
 * progression. Les droits sont verifies par les services.
 */
@Controller
@RequestMapping("/etudiant/stages/{stageId}")
public class EtudiantSuiviWebController {
	private final ControleAcces controleAcces;
    private static final String VUE_PROGRESSION = "etudiant/progression-form";
    private static final String VUE_LIVRABLE = "etudiant/livrable-form";

    private final IStageService stageService;
    private final IProgressionService progressionService;
    private final ILivrableService livrableService;
    private final SuiviStageVue suivi;
    public EtudiantSuiviWebController(

            IStageService stageService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService,
            ControleAcces controleAcces) {

        this.stageService = stageService;

        this.progressionService = progressionService;

        this.livrableService = livrableService;

        this.controleAcces = controleAcces;

        this.suivi = new SuiviStageVue(
                stageService,
                reunionService,
                progressionService,
                livrableService,
                observationService);
    }
    private boolean autoriserSuivi(
            Long stageId,
            RedirectAttributes redirect) {

        Stage stage = stageService.findById(stageId);

        // Verifier l'identite de l'etudiant
        controleAcces.verifierEtudiant(stage);

        // Verifier le statut du stage
        if (stage.getStatut() != StatutStage.EN_COURS) {

            redirect.addFlashAttribute(
                    "erreur",
                    "Les operations de suivi sont autorisees "
                    + "uniquement pour un stage en cours.");

            return false;
        }

        return true;
    }
    
    private void ajouterStageAuModele(
            Model model, Long stageId) {

        Stage stage = stageService.findById(stageId);

        controleAcces.verifierEtudiant(stage);

        model.addAttribute(
                "stage", new StageEtudiantVue(stage));
    }
    // ------------------------------------------------------------
    // Progressions
    // ------------------------------------------------------------
 // ------------------------------------------------------------
 // Progressions
 // ------------------------------------------------------------

 // 1. Afficher le formulaire de creation

 @GetMapping("/progressions/nouvelle")
 public String nouvelleProgression(

         @PathVariable Long stageId,
         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "progressions");
     }

     ajouterStageAuModele(model, stageId);

     model.addAttribute(
             "progressionForm",
             new ProgressionForm());

     return VUE_PROGRESSION;
 }


 // 2. Enregistrer une nouvelle progression

 @PostMapping("/progressions")
 public String declarerProgression(

         @PathVariable Long stageId,

         @Valid @ModelAttribute("progressionForm")
         ProgressionForm form,

         BindingResult result,
         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "progressions");
     }

     form.setId(null);

     if (result.hasErrors()) {

         ajouterStageAuModele(model, stageId);

         return VUE_PROGRESSION;
     }

     try {

         progressionService.declarer(
                 stageId, form.versEntite());

     } catch (BusinessException e) {

         model.addAttribute(
                 "erreurFormulaire", e.getMessage());

         ajouterStageAuModele(model, stageId);

         return VUE_PROGRESSION;
     }

     redirect.addFlashAttribute(
             "succes",
             "Votre avancement a ete declare. "
             + "Il est en attente de validation.");

     return retourStage(stageId, "progressions");
 }


 // 3. Afficher le formulaire de modification

 @GetMapping("/progressions/{progressionId}/modifier")
 public String modifierProgression(

         @PathVariable Long stageId,
         @PathVariable Long progressionId,
         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "progressions");
     }

     ajouterStageAuModele(model, stageId);

     model.addAttribute(
             "progressionForm",

             ProgressionForm.depuis(
                 suivi.trouverProgression(
                     stageId, progressionId)));

     return VUE_PROGRESSION;
 }


 // 4. Enregistrer les modifications

 @PostMapping("/progressions/{progressionId}")
 public String mettreAJourProgression(

         @PathVariable Long stageId,
         @PathVariable Long progressionId,

         @Valid @ModelAttribute("progressionForm")
         ProgressionForm form,

         BindingResult result,
         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "progressions");
     }

     form.setId(progressionId);

     if (result.hasErrors()) {

         ajouterStageAuModele(model, stageId);

         return VUE_PROGRESSION;
     }

     try {

         suivi.trouverProgression(
                 stageId, progressionId);

         progressionService.modifier(
                 progressionId, form.versEntite());

     } catch (BusinessException e) {

         model.addAttribute(
                 "erreurFormulaire", e.getMessage());

         ajouterStageAuModele(model, stageId);

         return VUE_PROGRESSION;
     }

     redirect.addFlashAttribute(
             "succes",
             "La progression a ete modifiee.");

     return retourStage(stageId, "progressions");
 }
    // ------------------------------------------------------------
    // Livrables
    // ------------------------------------------------------------

 @GetMapping("/livrables/nouveau")
 public String nouveauLivrable(

         @PathVariable Long stageId,

         @RequestParam(required = false)
         Long progressionId,

         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "livrables");
     }

     if (progressionId != null) {

         suivi.trouverProgression(
                 stageId, progressionId);
     }

     LivrableForm form = new LivrableForm();

     form.setProgressionId(progressionId);

     model.addAttribute("livrableForm", form);

     preparerLivrable(model, stageId);

     return VUE_LIVRABLE;
 }

 @PostMapping("/livrables")
 public String deposerLivrable(

         @PathVariable Long stageId,

         @Valid @ModelAttribute("livrableForm")
         LivrableForm form,

         BindingResult result,
         Model model,
         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "livrables");
     }

     if (result.hasErrors()) {

         preparerLivrable(model, stageId);

         return VUE_LIVRABLE;
     }

     try {

         livrableService.deposer(
                 stageId,
                 form.getProgressionId(),
                 form.versEntite());

     } catch (BusinessException e) {

         model.addAttribute(
                 "erreurFormulaire", e.getMessage());

         preparerLivrable(model, stageId);

         return VUE_LIVRABLE;
     }

     redirect.addFlashAttribute(
             "succes",
             "Le livrable a ete depose.");

     return retourStage(stageId, "livrables");
 }

 @PostMapping("/livrables/{livrableId}/associer")
 public String associerLivrable(

         @PathVariable Long stageId,
         @PathVariable Long livrableId,

         @RequestParam(required = false)
         Long progressionId,

         RedirectAttributes redirect) {

     if (!autoriserSuivi(stageId, redirect)) {

         return retourStage(stageId, "livrables");
     }

     if (progressionId == null) {

         redirect.addFlashAttribute(
                 "erreur",
                 "Veuillez choisir une progression.");

         return retourStage(stageId, "livrables");
     }

     try {

         // Verifier le livrable
         suivi.trouverLivrable(stageId, livrableId);

         // Verifier la progression
         suivi.trouverProgression(stageId, progressionId);

         livrableService.associerProgression(
                 livrableId, progressionId);

         redirect.addFlashAttribute(
                 "succes",
                 "Le livrable a ete associe a la progression.");

     } catch (BusinessException e) {

         redirect.addFlashAttribute(
                 "erreur", e.getMessage());
     }

     return retourStage(stageId, "livrables");
 }

    // ------------------------------------------------------------
    // Outils
    // ------------------------------------------------------------
 private void preparerLivrable(
	        Model model, Long stageId) {

	    ajouterStageAuModele(model, stageId);

	    model.addAttribute(
	            "progressions",
	            suivi.progressions(stageId));
	}
    private static String retourStage(Long stageId, String ancre) {
        return "redirect:/etudiant/stages/" + stageId + "#" + ancre;
    }
}
