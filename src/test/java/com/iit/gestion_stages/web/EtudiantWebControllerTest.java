package com.iit.gestion_stages.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.iit.gestion_stages.config.SecurityConfig;
import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.model.Livrable;
import com.iit.gestion_stages.model.Observation;
import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.Stage;

@WebMvcTest
@Import(SecurityConfig.class)
class EtudiantWebControllerTest extends WebTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void connecterEtudiant() {
        when(controleAcces.utilisateurConnecte()).thenReturn(etudiant());
    }

    @Test
    @WithMockUser(username = "amira@iit.tn", roles = "ETUDIANT")
    void dashboardAfficheSesStages() throws Exception {

        when(stageService.findByEtudiant(3L)).thenReturn(List.of(stage()));

        mockMvc.perform(get("/etudiant/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/dashboard"))
                .andExpect(model().attribute("roleConnecte", "ETUDIANT"))
                .andExpect(content().string(containsString("Application de gestion des stages")))
                .andExpect(content().string(containsString("SoftTech")));

        verify(stageService).findByEtudiant(3L);
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void detailStageAfficheProgressionsLivrablesEtObservations() throws Exception {

        Stage stage = stage();
        Progression progression = new Progression(
                "Maquettes terminees", "Maquettes validees avec l'entreprise", stage);
        progression.setId(5L);

        Livrable livrable = new Livrable();
        livrable.setId(8L);
        livrable.setTitre("Rapport intermediaire");
        livrable.setLien("https://exemple.tn/rapport.pdf");
        livrable.setStage(stage);

        Observation observation = new Observation(
                "Bon travail, continuez ainsi.", stage, enseignant());
        observation.setId(9L);

        when(stageService.findById(10L)).thenReturn(stage);
        when(progressionService.findByStage(10L)).thenReturn(List.of(progression));
        when(livrableService.findByStage(10L)).thenReturn(List.of(livrable));
        when(observationService.findGeneralesByStage(10L)).thenReturn(List.of(observation));

        mockMvc.perform(get("/etudiant/stages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/stage-detail"))
                .andExpect(content().string(containsString("Maquettes terminees")))
                .andExpect(content().string(containsString("Rapport intermediaire")))
                .andExpect(content().string(containsString("Bon travail, continuez ainsi.")))
                .andExpect(content().string(containsString("/etudiant/stages/10/livrables/8/associer")));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void declarerUneProgression() throws Exception {

        mockMvc.perform(post("/etudiant/stages/10/progressions").with(csrf())
                        .param("titre", "Analyse terminee")
                        .param("description", "Le cahier des charges est redige."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/stages/10#progressions"))
                .andExpect(flash().attributeExists("succes"));

        verify(progressionService).declarer(eq(10L), any(Progression.class));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void deposerUnLivrableSansProgression() throws Exception {

        mockMvc.perform(post("/etudiant/stages/10/livrables").with(csrf())
                        .param("titre", "Rapport final")
                        .param("lien", "https://exemple.tn/rapport.pdf")
                        .param("progressionId", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/stages/10#livrables"));

        verify(livrableService).deposer(eq(10L), isNull(), any(Livrable.class));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void deposerUnLivrableErreurMetierConserveLaSaisie() throws Exception {

        when(stageService.findById(10L)).thenReturn(stage());
        when(livrableService.deposer(eq(10L), isNull(), any(Livrable.class)))
                .thenThrow(new BusinessException("Une description ou un lien est obligatoire."));

        mockMvc.perform(post("/etudiant/stages/10/livrables").with(csrf())
                        .param("titre", "Rapport final"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/livrable-form"))
                .andExpect(content().string(containsString("Une description ou un lien est obligatoire.")))
                .andExpect(content().string(containsString("value=\"Rapport final\"")));
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void accueilRedirigeVersLeDashboardEtudiant() throws Exception {

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/dashboard"));
    }
}
