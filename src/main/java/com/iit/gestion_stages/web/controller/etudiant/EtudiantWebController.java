package com.iit.gestion_stages.web.controller.etudiant;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.Utilisateur;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.web.controller.SuiviStageVue;
import com.iit.gestion_stages.web.view.StageEtudiantVue;

@Controller
@RequestMapping("/etudiant")
public class EtudiantWebController {

    private final IStageService stageService;
    private final ControleAcces controleAcces;
    private final SuiviStageVue suivi;

    // Constructeur

    public EtudiantWebController(

            IStageService stageService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService,
            ControleAcces controleAcces) {

        this.stageService = stageService;

        this.controleAcces = controleAcces;

        this.suivi = new SuiviStageVue(
                stageService,
                reunionService,
                progressionService,
                livrableService,
                observationService);
    }

    // ---------------------------------------------------------
    // Tableau de bord de l'etudiant
    // ---------------------------------------------------------

    @GetMapping({"", "/dashboard"})
    public String dashboard(Model model) {

        Utilisateur etudiant =
                controleAcces.utilisateurConnecte();

        List<StageEtudiantVue> stages =

                stageService.findByEtudiant(
                        etudiant.getId())

                    .stream()

                    .map(StageEtudiantVue::new)

                    .toList();

        model.addAttribute("stages", stages);

        return "etudiant/dashboard";
    }

    // ---------------------------------------------------------
    // Details du stage
    // ---------------------------------------------------------

    @GetMapping("/stages/{id}")
    public String detail(

            @PathVariable Long id,
            Model model) {

        Stage stage = stageService.findById(id);

        // Verifier que le stage appartient a l'etudiant
        controleAcces.verifierEtudiant(stage);

        boolean enCours =
                stage.getStatut() == StatutStage.EN_COURS;

        boolean termine =
                stage.getStatut() == StatutStage.TERMINE;

        boolean interrompu =
                stage.getStatut() == StatutStage.INTERROMPU;

        boolean enAttente =
                stage.getStatut() == StatutStage.PLANIFIE;

        boolean annule =
                stage.getStatut() == StatutStage.ANNULE;

        // Consultation du suivi
        boolean suiviAccessible =
                enCours || termine || interrompu;

        if (suiviAccessible) {

            suivi.remplir(model, id);

        } else {

            model.addAttribute("reunions", List.of());

            model.addAttribute("progressions", List.of());

            model.addAttribute("livrables", List.of());

            model.addAttribute("observationsGenerales", List.of());

            model.addAttribute("livrablesParProgression", Map.of());

            model.addAttribute("observationsParProgression", Map.of());

            model.addAttribute("observationsParLivrable", Map.of());

            // Nouvelles instructions
            model.addAttribute(
                    "observationsLieesParProgression", Map.of());

            model.addAttribute(
                    "observationsLieesParLivrable", Map.of());
        }

        // Remplacer l'entite Stage dans le modele
        // par l'objet d'affichage filtre

        model.addAttribute(
                "stage", new StageEtudiantVue(stage));

        // Actions disponibles selon le statut

        model.addAttribute(
                "peutDeclarerProgression", enCours);

        model.addAttribute(
                "peutModifierProgression", enCours);

        model.addAttribute(
                "peutDeposerLivrable", enCours);

        model.addAttribute(
                "peutAssocierLivrable", enCours);

        model.addAttribute(
                "suiviAccessible", suiviAccessible);

        model.addAttribute(
                "stageEnAttente", enAttente);

        model.addAttribute(
                "stageTermine", termine);

        model.addAttribute(
                "stageInterrompu", interrompu);

        model.addAttribute(
                "stageAnnule", annule);

        return "etudiant/stage-detail";
    }
}