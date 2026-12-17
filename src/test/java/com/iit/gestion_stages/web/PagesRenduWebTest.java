package com.iit.gestion_stages.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.iit.gestion_stages.config.SecurityConfig;
import com.iit.gestion_stages.model.Livrable;
import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.Reunion;
import com.iit.gestion_stages.model.Stage;

/**
 * Verifie que chaque page Thymeleaf se rend sans erreur
 * (expressions, fragments, formulaires).
 */
@WebMvcTest
@Import(SecurityConfig.class)
class PagesRenduWebTest extends WebTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pageDeConnexion() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void pagesAdmin() throws Exception {

        when(controleAcces.utilisateurConnecte()).thenReturn(admin());
        Stage stage = stage();
        when(stageService.findAll()).thenReturn(List.of(stage));
        when(stageService.findById(10L)).thenReturn(stage);
        when(etudiantService.findAll()).thenReturn(List.of(etudiant()));
        when(etudiantService.findById(3L)).thenReturn(etudiant());
        when(enseignantService.findAll()).thenReturn(List.of(enseignant()));
        when(enseignantService.findById(2L)).thenReturn(enseignant());
        when(entrepriseService.findAll()).thenReturn(List.of(stage.getEntreprise()));
        when(entrepriseService.findById(4L)).thenReturn(stage.getEntreprise());

        String[][] pages = {
            {"/admin/etudiants", "admin/etudiants/liste", "MAT-001"},
            {"/admin/etudiants/nouveau", "admin/etudiants/form", "Nouvel étudiant"},
            {"/admin/etudiants/3/modifier", "admin/etudiants/form", "Laisser vide"},
            {"/admin/enseignants", "admin/enseignants/liste", "Genie logiciel"},
            {"/admin/enseignants/nouveau", "admin/enseignants/form", "Nouvel enseignant"},
            {"/admin/enseignants/2/modifier", "admin/enseignants/form", "Laisser vide"},
            {"/admin/entreprises", "admin/entreprises/liste", "SoftTech"},
            {"/admin/entreprises/nouveau", "admin/entreprises/form", "Nouvelle entreprise"},
            {"/admin/entreprises/4/modifier", "admin/entreprises/form", "SoftTech"},
            {"/admin/stages", "admin/stages/liste", "Application de gestion des stages"},
            {"/admin/stages/nouveau", "admin/stages/form", "Choisir un étudiant"},
            {"/admin/stages/10/modifier", "admin/stages/form", "2026-02-01"},
        };

        for (String[] page : pages) {
            mockMvc.perform(get(page[0]))
                    .andExpect(status().isOk())
                    .andExpect(view().name(page[1]))
                    .andExpect(content().string(containsString(page[2])));
        }
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void pagesEnseignant() throws Exception {

        when(controleAcces.utilisateurConnecte()).thenReturn(enseignant());
        Stage stage = stage();

        Reunion reunion = new Reunion(
                LocalDateTime.of(2026, 3, 10, 14, 30), "Point d'avancement", stage);
        reunion.setId(6L);

        Progression progression = new Progression("Analyse", "Description", stage);
        progression.setId(5L);

        Livrable livrable = new Livrable();
        livrable.setId(8L);
        livrable.setTitre("Rapport");
        livrable.setLien("https://exemple.tn/r.pdf");
        livrable.setStage(stage);

        when(stageService.findById(10L)).thenReturn(stage);
        when(reunionService.findByStage(10L)).thenReturn(List.of(reunion));
        when(progressionService.findByStage(10L)).thenReturn(List.of(progression));
        when(livrableService.findByStage(10L)).thenReturn(List.of(livrable));

        String[][] pages = {
            {"/enseignant/stages/10", "enseignant/stage-detail", "Point d&#39;avancement"},
            {"/enseignant/stages/10/reunions/nouvelle", "enseignant/reunion-form", "Planifier"},
            {"/enseignant/stages/10/reunions/6/modifier", "enseignant/reunion-form", "2026-03-10T14:30"},
            {"/enseignant/stages/10/observations/nouvelle", "enseignant/observation-form", "Observation générale"},
            {"/enseignant/stages/10/observations/nouvelle?progressionId=5", "enseignant/observation-form", "Sur la progression"},
            {"/enseignant/stages/10/observations/nouvelle?livrableId=8", "enseignant/observation-form", "Sur le livrable"},
        };

        for (String[] page : pages) {
            mockMvc.perform(get(page[0]))
                    .andExpect(status().isOk())
                    .andExpect(view().name(page[1]))
                    .andExpect(content().string(containsString(page[2])));
        }

        // Reunion d'un autre stage -> 404
        mockMvc.perform(get("/enseignant/stages/10/reunions/999/modifier"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void pagesEtudiant() throws Exception {

        when(controleAcces.utilisateurConnecte()).thenReturn(etudiant());
        Stage stage = stage();

        Progression progression = new Progression("Analyse", "Description", stage);
        progression.setId(5L);

        when(stageService.findById(10L)).thenReturn(stage);
        when(progressionService.findByStage(10L)).thenReturn(List.of(progression));

        String[][] pages = {
            {"/etudiant/stages/10/progressions/nouvelle", "etudiant/progression-form", "Déclarer"},
            {"/etudiant/stages/10/progressions/5/modifier", "etudiant/progression-form", "Analyse"},
            {"/etudiant/stages/10/livrables/nouveau", "etudiant/livrable-form", "Livrable général"},
            {"/etudiant/stages/10/livrables/nouveau?progressionId=5", "etudiant/livrable-form", "selected"},
        };

        for (String[] page : pages) {
            mockMvc.perform(get(page[0]))
                    .andExpect(status().isOk())
                    .andExpect(view().name(page[1]))
                    .andExpect(content().string(containsString(page[2])));
        }
    }
}
