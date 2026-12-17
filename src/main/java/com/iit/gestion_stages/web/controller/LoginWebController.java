package com.iit.gestion_stages.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page de connexion personnalisee.
 *
 * Le POST /login est traite par Spring Security (formLogin).
 * Remarque : cette page n'est servie que si SecurityConfig declare
 * .loginPage("/login") ; sinon Spring Security genere sa propre page.
 */
@Controller
public class LoginWebController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
