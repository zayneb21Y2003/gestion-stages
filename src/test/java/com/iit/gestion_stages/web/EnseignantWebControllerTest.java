package com.iit.gestion_stages.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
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
import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.model.Progression;
import com.iit.gestion_stages.model.Stage;

@WebMvcTest
@Import(SecurityConfig.class)
class EnseignantWebControllerTest extends WebTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void connecterEnseignant() {
        when(controleAcces.utilisateurConnecte()).thenReturn(enseignant());
    }

    @Test
    @WithMockUser(username = "sami@iit.tn", roles = "ENSEIGNANT")
    void dashboardAfficheLesStagesEncadres() throws Exception {

        when(stageService.findByEnseignant(2L)).thenReturn(List.of(stage()));

        mockMvc.perform(get("/enseignant/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/dashboard"))
                .andExpect(model().attribute("roleConnecte", "ENSEIGNANT"))
                .andExpect(content().string(containsString("Application de gestion des stages")))
                .andExpect(content().string(containsString("Amira")));

        verify(stageService).findByEnseignant(2L);
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void detailStageAfficheLesBoutonsDeValidationPourUneProgressionEnAttente() throws Exception {

        Stage stage = stage();
        Progression progression = new Progression(
                "Analyse terminee", "Cahier des charges redige", stage);
        progression.setId(5L);

        when(stageService.findById(10L)).thenReturn(stage);
        when(progressionService.findByStage(10L)).thenReturn(List.of(progression));

        mockMvc.perform(get("/enseignant/stages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/stage-detail"))
                .andExpect(content().string(containsString("Analyse terminee")))
                .andExpect(content().string(containsString("/enseignant/stages/10/progressions/5/valider")))
                .andExpect(content().string(containsString("/enseignant/stages/10/progressions/5/corriger")));
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void validerUneProgression() throws Exception {

        mockMvc.perform(post("/enseignant/stages/10/progressions/5/valider").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/stages/10#progressions"))
                .andExpect(flash().attributeExists("succes"));

        verify(progressionService).valider(5L);
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void validerUneProgressionDejaTraiteeAfficheLErreurDuService() throws Exception {

        when(progressionService.valider(5L))
                .thenThrow(new BusinessException("La progression doit etre en attente."));

        mockMvc.perform(post("/enseignant/stages/10/progressions/5/valider").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/enseignant/stages/10#progressions"))
                .andExpect(flash().attribute("erreur", "La progression doit etre en attente."));
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void validerUneProgressionDUnAutreStageAfficheLaPage403() throws Exception {

        when(progressionService.valider(anyLong()))
                .thenThrow(new ForbiddenOperationException(
                        "Vous n'etes pas l'encadrant de ce stage."));

        mockMvc.perform(post("/enseignant/stages/10/progressions/5/valider").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    @Test
    @WithMockUser(roles = "ENSEIGNANT")
    void ajouterObservationVideRefusee() throws Exception {

        when(stageService.findById(10L)).thenReturn(stage());

        mockMvc.perform(post("/enseignant/stages/10/observations").with(csrf())
                        .param("contenu", "  "))
                .andExpect(status().isOk())
                .andExpect(view().name("enseignant/observation-form"))
                .andExpect(model().attributeHasFieldErrors("observationForm", "contenu"));

        verify(observationService, never()).ajouterGenerale(anyLong(), org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void espaceEnseignantInterditAUnEtudiant() throws Exception {

        mockMvc.perform(get("/enseignant/dashboard"))
                .andExpect(status().isForbidden());
    }
}
