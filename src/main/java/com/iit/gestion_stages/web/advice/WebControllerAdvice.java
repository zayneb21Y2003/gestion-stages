package com.iit.gestion_stages.web.advice;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.exception.ResourceNotFoundException;
import com.iit.gestion_stages.model.Utilisateur;
import com.iit.gestion_stages.security.ControleAcces;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Advice commun a tous les controleurs SSR (package web uniquement,
 * les controleurs REST de l'API ne sont pas concernes).
 *
 * - fournit l'utilisateur connecte, son role et les libelles des
 *   statuts a toutes les vues ;
 * - traduit les exceptions metier en pages d'erreur HTML.
 */
@ControllerAdvice(basePackages = "com.iit.gestion_stages.web")
public class WebControllerAdvice {
	private static final Map<String, String> LIBELLES_STAGE =
	        new LinkedHashMap<>();

	private static final Map<String, String> LIBELLES_PROGRESSION =
	        new LinkedHashMap<>();

	private static final Map<String, String> LIBELLES_SOUTENANCE =
	        new LinkedHashMap<>();
	static {

	    // Statuts du stage
	    LIBELLES_STAGE.put("PLANIFIE", "En attente");
	    LIBELLES_STAGE.put("EN_COURS", "En cours");
	    LIBELLES_STAGE.put("TERMINE", "Terminé");
	    LIBELLES_STAGE.put("ANNULE", "Annulé");
	    LIBELLES_STAGE.put("INTERROMPU", "Interrompu");

	    // Statuts des progressions
	    LIBELLES_PROGRESSION.put("EN_ATTENTE", "En attente");
	    LIBELLES_PROGRESSION.put("VALIDEE", "Validée");
	    LIBELLES_PROGRESSION.put("A_CORRIGER", "À corriger");

	    // Statuts de la soutenance
	    LIBELLES_SOUTENANCE.put("NON_PLANIFIEE", "Non planifiée");
	    LIBELLES_SOUTENANCE.put("PLANIFIEE", "Planifiée");
	    LIBELLES_SOUTENANCE.put("REALISEE", "Réalisée");
	    LIBELLES_SOUTENANCE.put("ANNULEE", "Annulée");
	}

    private final ControleAcces controleAcces;

    public WebControllerAdvice(ControleAcces controleAcces) {
        this.controleAcces = controleAcces;
    }

    // ------------------------------------------------------------
    // Attributs communs a toutes les vues
    // ------------------------------------------------------------

    @ModelAttribute
    public void attributsCommuns(
            Model model, HttpServletRequest request) {

        Utilisateur utilisateur =
                chercherUtilisateurConnecte();

        model.addAttribute("cheminCourant",
                request.getRequestURI().substring(
                        request.getContextPath().length()));

        model.addAttribute("utilisateurConnecte",
                utilisateur);

        model.addAttribute("roleConnecte",
                RoleWeb.de(utilisateur));

        model.addAttribute("libellesStage",
                LIBELLES_STAGE);

        model.addAttribute("libellesProgression",
                LIBELLES_PROGRESSION);

        model.addAttribute("libellesSoutenance",
                LIBELLES_SOUTENANCE);
    }

    // ------------------------------------------------------------
    // Gestion des erreurs
    // ------------------------------------------------------------

    @ExceptionHandler(ForbiddenOperationException.class)
    public ModelAndView interdit(ForbiddenOperationException ex) {

        return vueErreur("error/403", HttpStatus.FORBIDDEN,
                ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView introuvable(ResourceNotFoundException ex) {

        return vueErreur("error/404", HttpStatus.NOT_FOUND,
                ex.getMessage());
    }

    // Exemple : /admin/stages/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView parametreInvalide(
            MethodArgumentTypeMismatchException ex) {

        return vueErreur("error/404", HttpStatus.NOT_FOUND,
                "La ressource demandée est introuvable.");
    }

    /**
     * Filet de securite : une BusinessException non interceptee par un
     * controleur renvoie vers la page precedente avec un message flash.
     */
    @ExceptionHandler(BusinessException.class)
    public String erreurMetier(BusinessException ex,
                               HttpServletRequest request) {

        RequestContextUtils.getOutputFlashMap(request)
                .put("erreur", ex.getMessage());

        return "redirect:" + pagePrecedente(request);
    }

    // ------------------------------------------------------------
    // Outils
    // ------------------------------------------------------------

    private Utilisateur chercherUtilisateurConnecte() {

        try {
            return controleAcces.utilisateurConnecte();
        } catch (ForbiddenOperationException e) {
            // Personne n'est connecte (page de login, erreurs...)
            return null;
        }
    }

    private ModelAndView vueErreur(String vue, HttpStatus statut,
                                   String message) {

        Utilisateur utilisateur = chercherUtilisateurConnecte();

        ModelAndView mav = new ModelAndView(vue);
        mav.setStatus(statut);
        mav.addObject("message", message);
        mav.addObject("utilisateurConnecte", utilisateur);
        mav.addObject("roleConnecte", RoleWeb.de(utilisateur));
        return mav;
    }

    /**
     * Retourne le chemin de la page precedente (header Referer)
     * uniquement s'il pointe vers cette application, sinon "/".
     */
    private String pagePrecedente(HttpServletRequest request) {

        String referer = request.getHeader("Referer");

        if (referer == null || referer.isBlank()) {
            return "/";
        }

        try {
            URI uri = URI.create(referer);

            if (uri.getHost() != null
                    && !uri.getHost().equalsIgnoreCase(
                            request.getServerName())) {
                return "/";
            }

            String chemin = uri.getRawPath();

            if (chemin == null || chemin.isBlank()
                    || !chemin.startsWith("/")
                    || chemin.startsWith("//")) {
                return "/";
            }

            String contexte = request.getContextPath();

            if (!contexte.isEmpty() && chemin.startsWith(contexte)) {
                chemin = chemin.substring(contexte.length());
            }

            return uri.getRawQuery() == null
                    ? chemin
                    : chemin + "?" + uri.getRawQuery();

        } catch (IllegalArgumentException e) {
            return "/";
        }
    }
}
