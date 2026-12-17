package com.iit.gestion_stages.web.controller.admin;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.service.IStageService;

/**
 * Tableau de bord de l'administrateur pedagogique : statistiques.
 */
@Controller
@RequestMapping("/admin")
public class AdminDashboardWebController {

    private static final int NB_DERNIERS_STAGES = 5;

    private final IStageService stageService;

    public AdminDashboardWebController(IStageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping({"", "/dashboard"})
    public String dashboard(Model model) {

        List<Stage> derniersStages = stageService.findAll().stream()
                .sorted(Comparator.comparing(Stage::getId,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(NB_DERNIERS_STAGES)
                .toList();

        model.addAttribute("stats", stageService.getStatistiques());
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("derniersStages", derniersStages);
        return "admin/dashboard";
    }
}
