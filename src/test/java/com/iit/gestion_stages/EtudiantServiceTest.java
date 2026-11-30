package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.service.IEtudiantService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class EtudiantServiceTest {

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private UtilisateurRepository utilisateurRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Administrateur admin;
    private Etudiant etudiantExistant;
    private Enseignant enseignant;

    private final String password = "Test1234!";

    // Preparation des donnees

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String hash = passwordEncoder.encode(password);

        admin = utilisateurRepos.save(
            new Administrateur(
                "Administration",
                "Test",
                "admin-" + suffixe + "@example.com",
                hash
            )
        );

        etudiantExistant = etudiantRepos.save(
            new Etudiant(
                "Ali",
                "Ahmed",
                "etu-" + suffixe + "@example.com",
                hash,
                "E-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        enseignant = enseignantRepos.save(
            new Enseignant(
                "Ben Ali",
                "Salah",
                "ens-" + suffixe + "@example.com",
                hash,
                "Informatique"
            )
        );

        entityManager.flush();

        connecter(admin.getEmail(), "ADMIN");
    }

    // Simulation de l'authentification

    private void connecter(String email, String role) {

        var auth =
            new UsernamePasswordAuthenticationToken(
                email,
                null,
                AuthorityUtils.createAuthorityList(
                    "ROLE_" + role)
            );

        SecurityContextHolder.getContext()
                .setAuthentication(auth);
    }

    @AfterEach
    void deconnecter() {

        SecurityContextHolder.clearContext();
    }

    // Preparation d'un nouvel etudiant

    private Etudiant creerDonneesEtudiant() {

        String suffixe = UUID.randomUUID().toString();

        return new Etudiant(
                "Trabelsi",
                "Amine",
                "nouveau-" + suffixe + "@example.com",
                password,
                "M-" + suffixe,
                "Reseaux et Securite",
                "3eme annee"
        );
    }

    // TEST 1 : Creation par l'administrateur

    @Test
    void creerEtudiantAdministrateur() {

        Etudiant donnees = creerDonneesEtudiant();

        Etudiant resultat =
                etudiantService.create(donnees);

        assertNotNull(resultat.getId());

        assertEquals(
                "Trabelsi",
                resultat.getNom());

        assertEquals(
                "Amine",
                resultat.getPrenom());

        assertEquals(
                "Reseaux et Securite",
                resultat.getFiliere());

        entityManager.flush();
        entityManager.clear();

        assertTrue(
            etudiantRepos.existsById(
                resultat.getId())
        );
    }

    // TEST 2 : Hachage du mot de passe

    @Test
    void verifierHachageMotDePasse() {

        Etudiant resultat = etudiantService.create(
                creerDonneesEtudiant());

        assertNotEquals(
                password,
                resultat.getMotDePasse());

        assertTrue(
            passwordEncoder.matches(
                password,
                resultat.getMotDePasse())
        );
    }

    // TEST 3 : Normalisation de l'email

    @Test
    void normaliserEmail() {

        Etudiant donnees = creerDonneesEtudiant();

        String email = donnees.getEmail();

        donnees.setEmail(
            "  " + email.toUpperCase(
                java.util.Locale.ROOT) + "  ");

        Etudiant resultat =
                etudiantService.create(donnees);

        assertEquals(
                email,
                resultat.getEmail());
    }

    // TEST 4 : Email deja utilise par un etudiant

    @Test
    void refuserEmailEtudiantExistant() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setEmail(
                etudiantExistant.getEmail());

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 5 : Email deja utilise par un enseignant

    @Test
    void refuserEmailEnseignantExistant() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setEmail(
                enseignant.getEmail());

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 6 : Email deja utilise par un administrateur

    @Test
    void refuserEmailAdministrateurExistant() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setEmail(admin.getEmail());

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 7 : Matricule deja utilise

    @Test
    void refuserMatriculeExistant() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setMatricule(
                etudiantExistant.getMatricule());

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 8 : Modification d'un etudiant

    @Test
    void modifierEtudiant() {

        Etudiant modification =
                creerDonneesEtudiant();

        modification.setNom("Ben Salah");
        modification.setPrenom("Youssef");
        modification.setFiliere("Cybersecurite");
        modification.setNiveau("4eme annee");

        Etudiant resultat = etudiantService.update(
                etudiantExistant.getId(),
                modification);

        assertEquals(
                etudiantExistant.getId(),
                resultat.getId());

        entityManager.flush();
        entityManager.clear();

        Etudiant resultatBD = etudiantRepos
                .findById(resultat.getId())
                .orElseThrow();

        assertEquals(
                "Ben Salah",
                resultatBD.getNom());

        assertEquals(
                "Youssef",
                resultatBD.getPrenom());

        assertEquals(
                "Cybersecurite",
                resultatBD.getFiliere());

        assertEquals(
                "4eme annee",
                resultatBD.getNiveau());
    }

    // TEST 9 : Consultation par identifiant

    @Test
    void consulterEtudiant() {

        Etudiant resultat = etudiantService.findById(
                etudiantExistant.getId());

        assertEquals(
                etudiantExistant.getId(),
                resultat.getId());

        assertEquals(
                etudiantExistant.getEmail(),
                resultat.getEmail());
    }

    // TEST 10 : Consultation de tous les etudiants

    @Test
    void consulterTousEtudiants() {

        Etudiant nouveau = etudiantService.create(
                creerDonneesEtudiant());

        var etudiants = etudiantService.findAll();

        assertTrue(
            etudiants.stream().anyMatch(
                e -> e.getId().equals(
                    etudiantExistant.getId()))
        );

        assertTrue(
            etudiants.stream().anyMatch(
                e -> e.getId().equals(
                    nouveau.getId()))
        );
    }

    // TEST 11 : Suppression sans stage

    @Test
    void supprimerEtudiantSansStage() {

        Long id = etudiantExistant.getId();

        etudiantService.delete(id);

        entityManager.flush();
        entityManager.clear();

        assertFalse(
                etudiantRepos.existsById(id));

        assertFalse(
                utilisateurRepos.existsById(id));
    }

    // TEST 12 : Suppression avec stage

    @Test
    void refuserSuppressionEtudiantAvecStage() {

        Entreprise entreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact-" + UUID.randomUUID()
                    + "@example.com",
                "74123456"
            )
        );

        Stage stage = new Stage(
                "Application de gestion des stages",
                "Developpement Spring Boot",
                LocalDate.now(),
                LocalDate.now().plusMonths(5),
                etudiantExistant,
                entreprise
        );

        stageRepos.saveAndFlush(stage);

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> etudiantService.delete(
                    etudiantExistant.getId())
        );
    }

    // TEST 13 : Etudiant sans nom

    @Test
    void refuserEtudiantSansNom() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setNom(" ");

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 14 : Etudiant sans matricule

    @Test
    void refuserEtudiantSansMatricule() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setMatricule(" ");

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 15 : Etudiant sans mot de passe

    @Test
    void refuserEtudiantSansMotDePasse() {

        Etudiant donnees = creerDonneesEtudiant();

        donnees.setMotDePasse(" ");

        assertThrows(
            BusinessException.class,

            () -> etudiantService.create(donnees)
        );
    }

    // TEST 16 : Creation interdite pour un enseignant

    @Test
    void refuserCreationParEnseignant() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> etudiantService.create(
                    creerDonneesEtudiant())
        );
    }

    // TEST 17 : Consultation administrative interdite

    @Test
    void refuserConsultationParEtudiant() {

        connecter(
                etudiantExistant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> etudiantService.findAll()
        );
    }

    // TEST 18 : Etudiant inexistant

    @Test
    void refuserEtudiantInexistant() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> etudiantService.findById(
                    Long.MAX_VALUE)
        );
    }
}