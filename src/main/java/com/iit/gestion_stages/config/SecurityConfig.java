package com.iit.gestion_stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpStatus;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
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
                "/error"
            ).permitAll()

            // Espace administrateur

            .requestMatchers("/admin/**")
                .hasRole("ADMIN")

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
                "/api/me",
                "/api/csrf"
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

        	    .failureUrl("/login?error")

        	    .successHandler((request, response, auth) -> {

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

            .logoutSuccessUrl("/login?logout")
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

        return http.build();
    }
}