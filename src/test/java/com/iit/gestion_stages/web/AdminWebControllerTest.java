package com.iit.gestion_stages.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.iit.gestion_stages.config.SecurityConfig;
import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.exception.ResourceNotFoundException;
import com.iit.gestion_stages.model.Etudiant;

@WebMvcTest
@Import(SecurityConfig.class)
class AdminWebControllerTest extends WebTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void connecterAdmin() {
        when(controleAcces.utilisateurConnecte()).thenReturn(admin());
    }

    // ------------------------------------------------------------
    // Tableau de bord
    // ------------------------------------------------------------

    @Test
    @WithMockUser(username = "admin@iit.tn", roles = "ADMIN")
    void dashboardAfficheLesStatistiques() throws Exception {

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("TOTAL_STAGES", 7L);
        stats.put("TOTAL_ETUDIANTS", 12L);
        stats.put("TOTAL_ENSEIGNANTS", 4L);
        stats.put("TOTAL_ENTREPRISES", 3L);
        stats.put("PLANIFIE", 2L);
        stats.put("EN_COURS", 5L);
        stats.put("TERMINE", 0L);
        stats.put("ANNULE", 0L);

        when(stageService.getStatistiques()).thenReturn(stats);
        when(stageService.findAll()).thenReturn(List.of(stage()));

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("stats", stats))
                .andExpect(model().attribute("roleConnecte", "ADMIN"))
                .andExpect(content().string(containsString("Tableau de bord")))
                .andExpect(content().string(containsString("Application de gestion des stages")));
    }

    // ------------------------------------------------------------
    // Creation d'un etudiant
    // ------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void creerEtudiantSucces() throws Exception {

        when(etudiantService.create(any(Etudiant.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/admin/etudiants").with(csrf())
                        .param("nom", "Trabelsi")
                        .param("prenom", "Amira")
                        .param("email", "amira@iit.tn")
                        .param("motDePasse", "Secret123")
                        .param("matricule", "MAT-001")
                        .param("filiere", "Informatique")
                        .param("niveau", "3eme annee"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/etudiants"))
                .andExpect(flash().attributeExists("succes"));

        verify(etudiantService).create(any(Etudiant.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void creerEtudiantErreurDeValidation() throws Exception {

        mockMvc.perform(post("/admin/etudiants").with(csrf())
                        .param("nom", "")
                        .param("prenom", "Amira")
                        .param("email", "pas-un-email")
                        .param("motDePasse", "Secret123")
                        .param("matricule", "MAT-001")
                        .param("filiere", "Informatique")
                        .param("niveau", "3eme annee"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(model().attributeHasFieldErrors("etudiantForm", "nom", "email"))
                // Les donnees saisies sont conservees
                .andExpect(content().string(containsString("value=\"Amira\"")));

        verify(etudiantService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void creerEtudiantErreurMetierAfficheeDansLeFormulaire() throws Exception {

        when(etudiantService.create(any(Etudiant.class)))
                .thenThrow(new BusinessException("Cet email est deja utilise."));

        mockMvc.perform(post("/admin/etudiants").with(csrf())
                        .param("nom", "Trabelsi")
                        .param("prenom", "Amira")
                        .param("email", "amira@iit.tn")
                        .param("motDePasse", "Secret123")
                        .param("matricule", "MAT-001")
                        .param("filiere", "Informatique")
                        .param("niveau", "3eme annee"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/etudiants/form"))
                .andExpect(model().attribute("erreurFormulaire", "Cet email est deja utilise."))
                .andExpect(content().string(containsString("Cet email est deja utilise.")))
                .andExpect(content().string(containsString("value=\"MAT-001\"")));
    }

    // ------------------------------------------------------------
    // Securite
    // ------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ETUDIANT")
    void adminInterditAUnEtudiant() throws Exception {

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        verify(stageService, never()).getStatistiques();
    }

    @Test
    void adminRedirigeVersLoginSansAuthentification() throws Exception {

        // Requete de navigateur (Accept: text/html) : redirection vers le formulaire
        mockMvc.perform(get("/admin/dashboard").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postSansJetonCsrfRefuse() throws Exception {

        mockMvc.perform(post("/admin/etudiants").param("nom", "X"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void ressourceIntrouvableAfficheLaPage404() throws Exception {

        when(etudiantService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Etudiant introuvable : 99"));

        mockMvc.perform(get("/admin/etudiants/99/modifier"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("Etudiant introuvable : 99")));
    }

    // ------------------------------------------------------------
    // Stages
    // ------------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void detailStageAfficheLesFormulairesAffectationEtStatut() throws Exception {

        when(stageService.findById(10L)).thenReturn(stage());
        when(enseignantService.findAll()).thenReturn(List.of(enseignant()));

        mockMvc.perform(get("/admin/stages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/detail"))
                .andExpect(model().attributeExists("affectationForm", "statutForm"))
                .andExpect(content().string(containsString("Enseignant encadrant")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void changementDeStatutRefuseAfficheLErreur() throws Exception {

        when(stageService.findById(10L)).thenReturn(stage());
        when(stageService.changerStatut(any(), any()))
                .thenThrow(new BusinessException(
                        "Transition de statut non autorisee : EN_COURS vers PLANIFIE"));

        mockMvc.perform(post("/admin/stages/10/statut").with(csrf())
                        .param("statut", "PLANIFIE"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/stages/detail"))
                .andExpect(content().string(containsString("Transition de statut non autorisee")));
    }
}
