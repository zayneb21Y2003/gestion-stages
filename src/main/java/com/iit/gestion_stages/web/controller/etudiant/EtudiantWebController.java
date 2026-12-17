package com.iit.gestion_stages.web.controller.etudiant;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.iit.gestion_stages.model.Utilisateur;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;
import com.iit.gestion_stages.web.controller.SuiviStageVue;

/**
 * Espace etudiant stagiaire : tableau de bord et detail de son stage.
 */
@Controller
@RequestMapping("/etudiant")
public class EtudiantWebController {

    private final IStageService stageService;
    private final ControleAcces controleAcces;
    private final SuiviStageVue suivi;

    public EtudiantWebController(
            IStageService stageService,
            IReunionService reunionService,
            IProgressionService progressionService,
            ILivrableService livrableService,
            IObservationService observationService,
            ControleAcces controleAcces) {

        this.stageService = stageService;
        this.controleAcces = controleAcces;
        this.suivi = new SuiviStageVue(stageService, reunionService,
                progressionService, livrableService, observationService);
    }

    @GetMapping({"", "/dashboard"})
    public String dashboard(Model model) {

        Utilisateur etudiant = controleAcces.utilisateurConnecte();

        model.addAttribute("stages",
                stageService.findByEtudiant(etudiant.getId()));
        return "etudiant/dashboard";
    }

    @GetMapping("/stages/{id}")
    public String detail(@PathVariable Long id, Model model) {
        suivi.remplir(model, id);
        return "etudiant/stage-detail";
    }
}
