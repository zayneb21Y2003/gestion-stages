package com.iit.gestion_stages.api.controller;

import java.util.Map;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.gestion_stages.api.dto.UtilisateurConnecteDTO;
import com.iit.gestion_stages.service.IUtilisateurService;

/**
 * Endpoints communs à tous les utilisateurs connectés.
 * La connexion elle-même se fait par POST /login (Spring Security).
 */
@RestController
@RequestMapping("/api")
public class AuthApiController {

    private final IUtilisateurService utilisateurService;

    public AuthApiController(IUtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /** Qui suis-je ? Angular l'appelle au démarrage pour connaître le rôle. */
    @GetMapping("/me")
    public UtilisateurConnecteDTO me() {
        return UtilisateurConnecteDTO.from(utilisateurService.getUtilisateurConnecte());
    }

    /**
     * Force la création du cookie XSRF-TOKEN. Angular l'appelle avant le POST /login.
     * (Public dans SecurityConfig.)
     */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }
}
