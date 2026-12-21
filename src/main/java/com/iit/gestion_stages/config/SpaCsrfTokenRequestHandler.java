package com.iit.gestion_stages.config;

import java.util.function.Supplier;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Gestion du jeton CSRF pour une application qui a deux clients :
 *  - Thymeleaf envoie le jeton masque (XOR) dans le champ cache _csrf ;
 *  - Angular renvoie la valeur brute du cookie XSRF-TOKEN dans l'en-tete
 *    X-XSRF-TOKEN.
 * Modele recommande par la documentation Spring Security (Single-Page Applications).
 */
final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestHandler plain = new CsrfTokenRequestAttributeHandler();

    private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       Supplier<CsrfToken> csrfToken) {
        // Protection BREACH pour les pages HTML (Thymeleaf)
        this.xor.handle(request, response, csrfToken);
        // Charger le jeton pour que le cookie XSRF-TOKEN soit toujours a jour
        csrfToken.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        String enTete = request.getHeader(csrfToken.getHeaderName());
        // En-tete present (Angular) -> valeur brute ; sinon champ de formulaire masque
        return (StringUtils.hasText(enTete) ? this.plain : this.xor)
                .resolveCsrfTokenValue(request, csrfToken);
    }
}
