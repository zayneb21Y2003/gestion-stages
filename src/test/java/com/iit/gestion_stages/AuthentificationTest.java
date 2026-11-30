package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.repository.UtilisateurRepository;
import com.iit.gestion_stages.security.CustomUserDetailsService;

@SpringBootTest
@Transactional
class AuthentificationTest {

    @Autowired
    private UtilisateurRepository utilisateurRepos;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private DaoAuthenticationProvider provider;

    private Administrateur admin;
    private Etudiant etudiant;
    private Enseignant enseignant;

    private final String password = "Test1234!";

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String hash = passwordEncoder.encode(password);

        admin = utilisateurRepos.save(
            new Administrateur(
                "Admin",
                "Test",
                "admin-" + suffixe + "@example.com",
                hash
            )
        );

        etudiant = utilisateurRepos.save(
            new Etudiant(
                "Etudiant",
                "Test",
                "etu-" + suffixe + "@example.com",
                hash,
                "E-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        enseignant = utilisateurRepos.save(
            new Enseignant(
                "Enseignant",
                "Test",
                "ens-" + suffixe + "@example.com",
                hash,
                "Informatique"
            )
        );

        provider = new DaoAuthenticationProvider(
                userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);
    }

    private Authentication authentifier(
            String email, String motDePasse) {

        return provider.authenticate(
            new UsernamePasswordAuthenticationToken(
                email,
                motDePasse
            )
        );
    }

    // TEST 1 : Authentification administrateur

    @Test
    void authentifierAdministrateur() {

        Authentication auth = authentifier(
                admin.getEmail(), password);

        assertTrue(auth.isAuthenticated());

        assertTrue(
            auth.getAuthorities().stream().anyMatch(
                a -> a.getAuthority().equals("ROLE_ADMIN")
            )
        );
    }

    // TEST 2 : Authentification etudiant

    @Test
    void authentifierEtudiant() {

        Authentication auth = authentifier(
                etudiant.getEmail(), password);

        assertTrue(auth.isAuthenticated());

        assertTrue(
            auth.getAuthorities().stream().anyMatch(
                a -> a.getAuthority().equals("ROLE_ETUDIANT")
            )
        );
    }

    // TEST 3 : Authentification enseignant

    @Test
    void authentifierEnseignant() {

        Authentication auth = authentifier(
                enseignant.getEmail(), password);

        assertTrue(auth.isAuthenticated());

        assertTrue(
            auth.getAuthorities().stream().anyMatch(
                a -> a.getAuthority().equals("ROLE_ENSEIGNANT")
            )
        );
    }

    // TEST 4 : Mot de passe incorrect

    @Test
    void refuserMotDePasseIncorrect() {

        assertThrows(
            BadCredentialsException.class,

            () -> authentifier(
                admin.getEmail(), "MotDePasseIncorrect")
        );
    }

    // TEST 5 : Utilisateur inexistant

    @Test
    void refuserUtilisateurInexistant() {

        assertThrows(
            BadCredentialsException.class,

            () -> authentifier(
                "absent-" + UUID.randomUUID()
                    + "@example.com",
                password)
        );
    }

    // TEST 6 : Verification du hachage

    @Test
    void verifierHachageMotDePasse() {

        assertNotEquals(
                password,
                admin.getMotDePasse());

        assertTrue(
            passwordEncoder.matches(
                password,
                admin.getMotDePasse())
        );
    }

    // TEST 7 : Email en majuscules

    @Test
    void authentifierEmailMajuscules() {

        Authentication auth = authentifier(
            admin.getEmail()
                .toUpperCase(java.util.Locale.ROOT),
            password
        );

        assertTrue(auth.isAuthenticated());
    }
}