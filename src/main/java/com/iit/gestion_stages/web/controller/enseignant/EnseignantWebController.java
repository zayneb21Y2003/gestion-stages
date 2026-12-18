package com.iit.gestion_stages.web.controller.enseignant;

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

@Controller
@RequestMapping("/enseignant")
public class EnseignantWebController {

    private final IStageService stageService;
    private final ControleAcces controleAcces;
    private final SuiviStageVue suivi;

    // Constructeur

    public EnseignantWebController(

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
    // Tableau de bord de l'enseignant
    // ---------------------------------------------------------

    @GetMapping({"", "/dashboard"})
    public String dashboard(Model model) {

        Utilisateur enseignant =
                controleAcces.utilisateurConnecte();

        // Recuperer tous ses stages affectes
        List<Stage> stages =
                stageService.findByEnseignant(
                        enseignant.getId());

        // Propositions en attente d'acceptation
        List<Stage> propositions = stages.stream()

                .filter(stage ->
                        stage.getStatut()
                        == StatutStage.PLANIFIE)

                .toList();

        // Stages deja acceptes
        List<Stage> stagesAcceptes = stages.stream()

                .filter(stage ->
                        stage.getStatut()
                        == StatutStage.EN_COURS

                        || stage.getStatut()
                        == StatutStage.TERMINE

                        || stage.getStatut()
                        == StatutStage.INTERROMPU)

                .toList();

        // Nombre de stages en cours
        long nombreEnCours = stages.stream()

                .filter(stage ->
                        stage.getStatut()
                        == StatutStage.EN_COURS)

                .count();

        // Nombre de stages termines
        long nombreTermines = stages.stream()

                .filter(stage ->
                        stage.getStatut()
                        == StatutStage.TERMINE)

                .count();

        // Nombre de stages interrompus
        long nombreInterrompus = stages.stream()

                .filter(stage ->
                        stage.getStatut()
                        == StatutStage.INTERROMPU)

                .count();

        // Attributs transmis au template
        model.addAttribute("stages", stages);

        model.addAttribute(
                "propositions", propositions);

        model.addAttribute(
                "stagesAcceptes", stagesAcceptes);

        model.addAttribute(
                "nombrePropositions", propositions.size());

        model.addAttribute(
                "nombreEnCours", nombreEnCours);

        model.addAttribute(
                "nombreTermines", nombreTermines);

        model.addAttribute(
                "nombreInterrompus", nombreInterrompus);

        return "enseignant/dashboard";
    }

    // ---------------------------------------------------------
    // Details d'un stage
    // ---------------------------------------------------------

    @GetMapping("/stages/{id}")
    public String detail(

            @PathVariable Long id,
            Model model) {

        Stage stage = stageService.findById(id);

        // Verifier que l'enseignant est bien affecte
        controleAcces.verifierEnseignant(stage);

        boolean enAttente =
                stage.getStatut() == StatutStage.PLANIFIE;

        boolean enCours =
                stage.getStatut() == StatutStage.EN_COURS;

        boolean termine =
                stage.getStatut() == StatutStage.TERMINE;

        boolean interrompu =
                stage.getStatut() == StatutStage.INTERROMPU;

        model.addAttribute("stage", stage);

        // Avant acceptation, ne pas charger le suivi pedagogique
        if (enAttente) {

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

        } else {

            stage = suivi.remplir(model, id);
        }

        // Actions selon le statut
        model.addAttribute(
                "peutAccepterEncadrement", enAttente);

        model.addAttribute(
                "peutRefuserEncadrement", enAttente);

        model.addAttribute(
                "peutGererReunions", enCours);

        model.addAttribute(
                "peutEvaluerProgressions", enCours);

        model.addAttribute(
                "peutAjouterObservation",
                enCours || termine);

        model.addAttribute(
                "peutValiderStage", enCours);

        model.addAttribute(
                "stageInterrompu", interrompu);

        model.addAttribute(
                "stageTermine", termine);

        model.addAttribute(
                "propositionEncadrement", enAttente);

        return "enseignant/stage-detail";
    }
}