package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Locale;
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
import com.iit.gestion_stages.service.IEnseignantService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class EnseignantServiceTest {

    @Autowired
    private IEnseignantService enseignantService;

    @Autowired
    private UtilisateurRepository utilisateurRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Administrateur admin;

    private Enseignant enseignantExistant;

    private Etudiant etudiant;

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

        enseignantExistant = enseignantRepos.save(
            new Enseignant(
                "Ben Ali",
                "Salah",
                "ens-" + suffixe + "@example.com",
                hash,
                "Developpement logiciel"
            )
        );

        etudiant = etudiantRepos.save(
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

    // Preparation d'un nouvel enseignant

    private Enseignant creerDonneesEnseignant() {

        String suffixe = UUID.randomUUID().toString();

        return new Enseignant(
                "Trabelsi",
                "Amine",
                "nouveau-" + suffixe + "@example.com",
                password,
                "Cybersecurite"
        );
    }

    // Preparation d'un stage

    private Stage creerStage() {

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
                etudiant,
                entreprise
        );

        stage.setEnseignant(enseignantExistant);

        return stageRepos.saveAndFlush(stage);
    }

    // TEST 1 : Creation par l'administrateur

    @Test
    void creerEnseignantAdministrateur() {

        Enseignant resultat =
                enseignantService.create(
                    creerDonneesEnseignant());

        assertNotNull(resultat.getId());

        assertEquals(
                "Trabelsi",
                resultat.getNom());

        assertEquals(
                "Amine",
                resultat.getPrenom());

        assertEquals(
                "Cybersecurite",
                resultat.getSpecialite());

        entityManager.flush();
        entityManager.clear();

        assertTrue(
            enseignantRepos.existsById(
                resultat.getId())
        );
    }

    // TEST 2 : Hachage du mot de passe

    @Test
    void verifierHachageMotDePasse() {

        Enseignant resultat =
                enseignantService.create(
                    creerDonneesEnseignant());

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

        Enseignant donnees =
                creerDonneesEnseignant();

        String email = donnees.getEmail();

        donnees.setEmail(
                "  " + email.toUpperCase(Locale.ROOT)
                + "  ");

        Enseignant resultat =
                enseignantService.create(donnees);

        assertEquals(
                email,
                resultat.getEmail());
    }

    // TEST 4 : Email deja utilise par un enseignant

    @Test
    void refuserEmailEnseignantExistant() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setEmail(
                enseignantExistant.getEmail());

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 5 : Email deja utilise par un etudiant

    @Test
    void refuserEmailEtudiantExistant() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setEmail(etudiant.getEmail());

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 6 : Email deja utilise par un administrateur

    @Test
    void refuserEmailAdministrateurExistant() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setEmail(admin.getEmail());

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 7 : Modification d'un enseignant

    @Test
    void modifierEnseignant() {

        Enseignant modification =
                creerDonneesEnseignant();

        modification.setNom("Ben Salah");

        modification.setPrenom("Mohamed");

        modification.setSpecialite(
                "Reseaux et Securite");

        Enseignant resultat =
                enseignantService.update(
                    enseignantExistant.getId(),
                    modification);

        assertEquals(
                enseignantExistant.getId(),
                resultat.getId());

        entityManager.flush();
        entityManager.clear();

        Enseignant resultatBD = enseignantRepos
                .findById(resultat.getId())
                .orElseThrow();

        assertEquals(
                "Ben Salah",
                resultatBD.getNom());

        assertEquals(
                "Mohamed",
                resultatBD.getPrenom());

        assertEquals(
                "Reseaux et Securite",
                resultatBD.getSpecialite());
    }

    // TEST 8 : Modification avec un email deja utilise

    @Test
    void refuserModificationEmailExistant() {

        Enseignant modification =
                creerDonneesEnseignant();

        modification.setEmail(etudiant.getEmail());

        assertThrows(
            BusinessException.class,

            () -> enseignantService.update(
                    enseignantExistant.getId(),
                    modification)
        );
    }

    // TEST 9 : Consultation par identifiant

    @Test
    void consulterEnseignant() {

        Enseignant resultat =
                enseignantService.findById(
                    enseignantExistant.getId());

        assertEquals(
                enseignantExistant.getId(),
                resultat.getId());

        assertEquals(
                enseignantExistant.getEmail(),
                resultat.getEmail());
    }

    // TEST 10 : Consultation de tous les enseignants

    @Test
    void consulterTousEnseignants() {

        Enseignant nouveau =
                enseignantService.create(
                    creerDonneesEnseignant());

        var enseignants =
                enseignantService.findAll();

        assertTrue(
            enseignants.stream().anyMatch(
                e -> e.getId().equals(
                    enseignantExistant.getId()))
        );

        assertTrue(
            enseignants.stream().anyMatch(
                e -> e.getId().equals(
                    nouveau.getId()))
        );
    }

    // TEST 11 : Suppression sans stage ni observation

    @Test
    void supprimerEnseignantSansAssociation() {

        Long id = enseignantExistant.getId();

        enseignantService.delete(id);

        entityManager.flush();
        entityManager.clear();

        assertFalse(
                enseignantRepos.existsById(id));

        assertFalse(
                utilisateurRepos.existsById(id));
    }

    // TEST 12 : Suppression avec stage

    @Test
    void refuserSuppressionEnseignantAvecStage() {

        creerStage();

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> enseignantService.delete(
                    enseignantExistant.getId())
        );
    }

    // TEST 13 : Suppression avec ancienne observation
    // apres changement d'encadrant

    @Test
    void refuserSuppressionAvecObservation() {

        Stage stage = creerStage();

        Observation observation = new Observation(
                "Respecter le planning du stage.",
                stage,
                enseignantExistant
        );

        observationRepos.saveAndFlush(observation);

        Long ancienEnseignantId =
                enseignantExistant.getId();

        // Creation d'un nouvel encadrant

        Enseignant nouvelEncadrant =
                enseignantService.create(
                    creerDonneesEnseignant());

        // Changement de l'encadrant du stage

        stage.setEnseignant(nouvelEncadrant);

        stageRepos.saveAndFlush(stage);

        entityManager.clear();

        // L'ancien enseignant n'encadre plus de stage

        assertFalse(
            stageRepos.existsByEnseignantId(
                ancienEnseignantId)
        );

        // Mais il possede encore une observation

        assertTrue(
            observationRepos.existsByEnseignantId(
                ancienEnseignantId)
        );

        assertThrows(
            BusinessException.class,

            () -> enseignantService.delete(
                    ancienEnseignantId)
        );
    }

    // TEST 14 : Enseignant sans nom

    @Test
    void refuserEnseignantSansNom() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setNom(" ");

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 15 : Enseignant sans specialite

    @Test
    void refuserEnseignantSansSpecialite() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setSpecialite(" ");

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 16 : Enseignant sans mot de passe

    @Test
    void refuserEnseignantSansMotDePasse() {

        Enseignant donnees =
                creerDonneesEnseignant();

        donnees.setMotDePasse(" ");

        assertThrows(
            BusinessException.class,

            () -> enseignantService.create(donnees)
        );
    }

    // TEST 17 : Creation interdite pour un etudiant

    @Test
    void refuserCreationParEtudiant() {

        connecter(etudiant.getEmail(), "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> enseignantService.create(
                    creerDonneesEnseignant())
        );
    }

    // TEST 18 : Modification interdite pour enseignant

    @Test
    void refuserModificationParEnseignant() {

        connecter(
                enseignantExistant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> enseignantService.update(
                    enseignantExistant.getId(),
                    creerDonneesEnseignant())
        );
    }

    // TEST 19 : Consultation administrative interdite

    @Test
    void refuserConsultationParEtudiant() {

        connecter(etudiant.getEmail(), "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> enseignantService.findAll()
        );
    }

    // TEST 20 : Enseignant inexistant

    @Test
    void refuserEnseignantInexistant() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> enseignantService.findById(
                    Long.MAX_VALUE)
        );
    }
}