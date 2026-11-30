package com.iit.gestion_stages.config;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.repository.UtilisateurRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initialiserAdministrateur(

            UtilisateurRepository utilisateurRepos,

            PasswordEncoder passwordEncoder,

            @Value("${app.admin.email:}")
            String email,

            @Value("${app.admin.password:}")
            String password) {

        return args -> {

            if (email.isBlank() || password.isBlank()) {
                return;
            }

            String identifiant = email.trim()
                    .toLowerCase(Locale.ROOT);

            if (!utilisateurRepos.existsByEmail(
                    identifiant)) {

                Administrateur admin =
                    new Administrateur(
                        "Administration",
                        "Systeme",
                        identifiant,
                        passwordEncoder.encode(password)
                    );

                utilisateurRepos.save(admin);

                System.out.println(
                    "Compte administrateur initial cree.");

            } else {

                System.out.println(
                    "Le compte initial existe deja.");
            }
        };
    }
}