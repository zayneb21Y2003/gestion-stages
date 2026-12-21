package com.iit.gestion_stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpStatus;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;


////Nous vérifierons les autorisations suivantes :
//Route	Accès autorisé
///login	Public
///css/**, /js/**, /images/**	Public, pour les ressources statiques nécessaires
///admin/**	Administrateur
///enseignant/**	Enseignant
///etudiant/**	Étudiant
///api/**	À configurer avec Nour selon les endpoints et leurs droits
//Nous vérifierons également :
//- L'intégration de la page de connexion personnalisée.
//- La protection CSRF des formulaires Thymeleaf.
//- La gestion des sessions et de la déconnexion.
//- Les redirections après authentification.//
//- La gestion des accès interdits.

//Authentification et vérification du rôle
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        // 1. Autorisations

        http.authorizeHttpRequests(auth -> auth

            // Ressources publiques

            .requestMatchers(
                "/login",
                "/css/**",
                "/js/**",
                "/images/**",
                "/error",
                "/api/csrf"
            ).permitAll()

            // Espace administrateur

            .requestMatchers(
                "/admin/**",
                "/api/admin/**"
            ).hasRole("ADMIN")

            // Espace enseignant

            .requestMatchers(
                "/enseignant/**",
                "/api/enseignant/**"
            ).hasRole("ENSEIGNANT")

            // Espace etudiant

            .requestMatchers(
                "/etudiant/**",
                "/api/etudiant/**"
            ).hasRole("ETUDIANT")

            // API communes aux enseignants et etudiants

            .requestMatchers(
                "/api/stages/**",
                "/api/reunions/**",
                "/api/progressions/**",
                "/api/livrables/**",
                "/api/observations/**"
            ).hasAnyRole("ENSEIGNANT", "ETUDIANT")

            // API communes aux utilisateurs connectes

            .requestMatchers(
                "/api/me"
            ).authenticated()

            // Autres API non autorisees explicitement

            .requestMatchers("/api/**")
                .denyAll()

            .anyRequest().authenticated()
        );

        // 2. Authentification

        http.formLogin(form -> form

        	    .loginPage("/login")

        	    .loginProcessingUrl("/login")

        	    // Echec : 401 pour Angular, redirection pour Thymeleaf
        	    .failureHandler((request, response, ex) -> {
        	        if (estAppelAngular(request)) {
        	            response.setStatus(HttpStatus.UNAUTHORIZED.value());
        	        } else {
        	            response.sendRedirect(
        	                request.getContextPath() + "/login?error");
        	        }
        	    })

        	    .successHandler((request, response, auth) -> {

                // Angular : pas de redirection, on renvoie 200
                // (le client appelle ensuite GET /api/me)
                if (estAppelAngular(request)) {
                    response.setStatus(HttpStatus.OK.value());
                    return;
                }

                boolean admin = auth.getAuthorities()
                    .stream()
                    .anyMatch(a ->
                        a.getAuthority()
                            .equals("ROLE_ADMIN"));

                boolean enseignant = auth.getAuthorities()
                    .stream()
                    .anyMatch(a ->
                        a.getAuthority()
                            .equals("ROLE_ENSEIGNANT"));

                if (admin) {

                    response.sendRedirect(
                        request.getContextPath()
                        + "/admin/dashboard");

                } else if (enseignant) {

                    response.sendRedirect(
                        request.getContextPath()
                        + "/enseignant/dashboard");

                } else {

                    response.sendRedirect(
                        request.getContextPath()
                        + "/etudiant/dashboard");
                }
            })

            .permitAll()
        );

        // 3. Deconnexion

        http.logout(logout -> logout

            .logoutSuccessHandler((request, response, auth) -> {
                if (estAppelAngular(request)) {
                    response.setStatus(HttpStatus.NO_CONTENT.value());
                } else {
                    response.sendRedirect(
                        request.getContextPath() + "/login?logout");
                }
            })
            .invalidateHttpSession(true)
            .clearAuthentication(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        );

        // 4. API : retourner 401 au lieu du formulaire HTML

        http.exceptionHandling(ex -> ex

            .defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(
                    HttpStatus.UNAUTHORIZED),

                PathPatternRequestMatcher
                    .withDefaults()
                    .matcher("/api/**")
            )
        );

        // 5. CSRF compatible Thymeleaf ET Angular :
        //    le jeton est aussi placé dans le cookie XSRF-TOKEN, qu'Angular
        //    lit et renvoie automatiquement dans l'en-tete X-XSRF-TOKEN.

        http.csrf(csrf -> csrf
            .csrfTokenRepository(
                CookieCsrfTokenRepository.withHttpOnlyFalse())
            .csrfTokenRequestHandler(
                new SpaCsrfTokenRequestHandler())
        );

        return http.build();
    }

    /** Requete envoyee par Angular (en-tete ajoute par l'intercepteur). */
    private static boolean estAppelAngular(HttpServletRequest request) {
        return "XMLHttpRequest".equals(
                request.getHeader("X-Requested-With"));
    }
}