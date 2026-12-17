package com.iit.gestion_stages.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.model.Utilisateur;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.web.advice.RoleWeb;

/**
 * Page d'accueil : redirige l'utilisateur vers le tableau de bord
 * correspondant a son role.
 */
@Controller
public class HomeWebController {

    private final ControleAcces controleAcces;

    public HomeWebController(ControleAcces controleAcces) {
        this.controleAcces = controleAcces;
    }

    @GetMapping("/")
    public String accueil() {

        Utilisateur utilisateur;

        try {
            utilisateur = controleAcces.utilisateurConnecte();
        } catch (ForbiddenOperationException e) {
            return "redirect:/login";
        }

        String role = RoleWeb.de(utilisateur);

        if (RoleWeb.ADMIN.equals(role)) {
            return "redirect:/admin/dashboard";
        }
        if (RoleWeb.ENSEIGNANT.equals(role)) {
            return "redirect:/enseignant/dashboard";
        }
        if (RoleWeb.ETUDIANT.equals(role)) {
            return "redirect:/etudiant/dashboard";
        }
        return "redirect:/login";
    }
}
