package com.iit.gestion_stages.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Rend la page de connexion personnalisee (login.html avec Pip).
 * Les filtres de securite sont desactives : tant que SecurityConfig ne declare pas
 * .loginPage("/login"), Spring Security sert sa propre page sur GET /login.
 */
@WebMvcTest
@AutoConfigureMockMvc(addFilters = false)
class LoginPageRenduWebTest extends WebTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pageDeConnexionAvecPip() throws Exception {

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("Bon retour")))
                .andExpect(content().string(containsString("id=\"pip\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("/js/login.js")))
                .andExpect(content().string(not(containsString("id=\"marqueurErreur\""))));
    }

    @Test
    void echecDeConnexion() throws Exception {

        mockMvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"marqueurErreur\"")))
                .andExpect(content().string(containsString("Connexion refusée")));
    }

    @Test
    void apresDeconnexion() throws Exception {

        mockMvc.perform(get("/login").param("logout", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"marqueurDeconnexion\"")))
                .andExpect(content().string(containsString("Vous êtes déconnecté")));
    }
}
