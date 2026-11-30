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
import com.iit.gestion_stages.service.IEntrepriseService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class EntrepriseServiceTest {

    @Autowired
    private IEntrepriseService entrepriseService;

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

    private Etudiant etudiant;

    private Enseignant enseignant;

    private Entreprise entrepriseExistante;

    // Preparation des donnees

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String password =
                passwordEncoder.encode("Test1234!");

        admin = utilisateurRepos.save(
            new Administrateur(
                "Administration",
                "Test",
                "admin-" + suffixe + "@example.com",
                password
            )
        );

        etudiant = etudiantRepos.save(
            new Etudiant(
                "Ali",
                "Ahmed",
                "etu-" + suffixe + "@example.com",
                password,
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
                password,
                "Informatique"
            )
        );

        entrepriseExistante = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact-" + suffixe + "@example.com",
                "74123456"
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

    // Preparation d'une nouvelle entreprise

    private Entreprise creerDonneesEntreprise() {

        String suffixe = UUID.randomUUID().toString();

        return new Entreprise(
                "Tech Solutions",
                "Tunis",
                "contact-" + suffixe + "@example.com",
                "71123456"
        );
    }

    // Preparation d'un stage associe a l'entreprise

    private Stage creerStage() {

        Stage stage = new Stage(
                "Application de gestion des stages",
                "Developpement Spring Boot",
                LocalDate.now(),
                LocalDate.now().plusMonths(5),
                etudiant,
                entrepriseExistante
        );

        stage.setEnseignant(enseignant);

        return stageRepos.saveAndFlush(stage);
    }

    // TEST 1 : Creation par l'administrateur

    @Test
    void creerEntrepriseAdministrateur() {

        Entreprise resultat =
                entrepriseService.create(
                    creerDonneesEntreprise());

        assertNotNull(resultat.getId());

        assertEquals(
                "Tech Solutions",
                resultat.getNom());

        assertEquals(
                "Tunis",
                resultat.getAdresse());

        assertEquals(
                "71123456",
                resultat.getTelephone());

        entityManager.flush();
        entityManager.clear();

        assertTrue(
            entrepriseRepos.existsById(
                resultat.getId())
        );
    }

    // TEST 2 : Verification de la persistance

    @Test
    void verifierPersistanceEntreprise() {

        Entreprise donnees =
                creerDonneesEntreprise();

        String email = donnees.getEmail();

        Entreprise resultat =
                entrepriseService.create(donnees);

        Long id = resultat.getId();

        entityManager.flush();
        entityManager.clear();

        Entreprise resultatBD = entrepriseRepos
                .findById(id)
                .orElseThrow();

        assertEquals(
                "Tech Solutions",
                resultatBD.getNom());

        assertEquals(
                "Tunis",
                resultatBD.getAdresse());

        assertEquals(
                email,
                resultatBD.getEmail());

        assertEquals(
                "71123456",
                resultatBD.getTelephone());
    }

    // TEST 3 : Modification d'une entreprise

    @Test
    void modifierEntreprise() {

        Entreprise modification =
                creerDonneesEntreprise();

        modification.setNom(
                "Cyber Security Solutions");

        modification.setAdresse("Sousse");

        modification.setTelephone("73123456");

        Entreprise resultat =
                entrepriseService.update(
                    entrepriseExistante.getId(),
                    modification);

        assertEquals(
                entrepriseExistante.getId(),
                resultat.getId());

        entityManager.flush();
        entityManager.clear();

        Entreprise resultatBD = entrepriseRepos
                .findById(resultat.getId())
                .orElseThrow();

        assertEquals(
                "Cyber Security Solutions",
                resultatBD.getNom());

        assertEquals(
                "Sousse",
                resultatBD.getAdresse());

        assertEquals(
                "73123456",
                resultatBD.getTelephone());

        assertEquals(
                modification.getEmail(),
                resultatBD.getEmail());
    }

    // TEST 4 : Consultation par identifiant

    @Test
    void consulterEntreprise() {

        Entreprise resultat =
                entrepriseService.findById(
                    entrepriseExistante.getId());

        assertEquals(
                entrepriseExistante.getId(),
                resultat.getId());

        assertEquals(
                entrepriseExistante.getNom(),
                resultat.getNom());
    }

    // TEST 5 : Consultation de toutes les entreprises

    @Test
    void consulterToutesEntreprises() {

        Entreprise nouvelle =
                entrepriseService.create(
                    creerDonneesEntreprise());

        var entreprises =
                entrepriseService.findAll();

        assertTrue(
            entreprises.stream().anyMatch(
                e -> e.getId().equals(
                    entrepriseExistante.getId()))
        );

        assertTrue(
            entreprises.stream().anyMatch(
                e -> e.getId().equals(
                    nouvelle.getId()))
        );
    }

    // TEST 6 : Suppression sans stage

    @Test
    void supprimerEntrepriseSansStage() {

        Long id = entrepriseExistante.getId();

        entrepriseService.delete(id);

        entityManager.flush();
        entityManager.clear();

        assertFalse(
                entrepriseRepos.existsById(id));
    }

    // TEST 7 : Suppression avec stage

    @Test
    void refuserSuppressionEntrepriseAvecStage() {

        creerStage();

        Long entrepriseId =
                entrepriseExistante.getId();

        entityManager.clear();

        assertTrue(
            stageRepos.existsByEntrepriseId(
                entrepriseId)
        );

        assertThrows(
            BusinessException.class,

            () -> entrepriseService.delete(
                    entrepriseId)
        );
    }

    // TEST 8 : Modification avec stage existant

    @Test
    void conserverStageApresModificationEntreprise() {

        Stage stage = creerStage();

        Long stageId = stage.getId();

        Long entrepriseId =
                entrepriseExistante.getId();

        Entreprise modification =
                creerDonneesEntreprise();

        modification.setNom(
                "Entreprise Nouvelle Identite");

        entrepriseService.update(
                entrepriseId,
                modification);

        entityManager.flush();
        entityManager.clear();

        Stage stageBD = stageRepos
                .findById(stageId)
                .orElseThrow();

        assertEquals(
                entrepriseId,
                stageBD.getEntreprise().getId());

        assertEquals(
                "Entreprise Nouvelle Identite",
                stageBD.getEntreprise().getNom());
    }

    // TEST 9 : Entreprise sans nom

    @Test
    void refuserEntrepriseSansNom() {

        Entreprise donnees =
                creerDonneesEntreprise();

        donnees.setNom(" ");

        assertThrows(
            BusinessException.class,

            () -> entrepriseService.create(donnees)
        );
    }

    // TEST 10 : Entreprise sans adresse

    @Test
    void refuserEntrepriseSansAdresse() {

        Entreprise donnees =
                creerDonneesEntreprise();

        donnees.setAdresse(" ");

        assertThrows(
            BusinessException.class,

            () -> entrepriseService.create(donnees)
        );
    }

    // TEST 11 : Creation interdite pour un etudiant

    @Test
    void refuserCreationParEtudiant() {

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> entrepriseService.create(
                    creerDonneesEntreprise())
        );
    }

    // TEST 12 : Modification interdite pour enseignant

    @Test
    void refuserModificationParEnseignant() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> entrepriseService.update(
                    entrepriseExistante.getId(),
                    creerDonneesEntreprise())
        );
    }

    // TEST 13 : Suppression interdite pour etudiant

    @Test
    void refuserSuppressionParEtudiant() {

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> entrepriseService.delete(
                    entrepriseExistante.getId())
        );
    }

    // TEST 14 : Consultation administrative interdite

    @Test
    void refuserConsultationParEnseignant() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> entrepriseService.findAll()
        );
    }

    // TEST 15 : Entreprise inexistante

    @Test
    void refuserEntrepriseInexistante() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> entrepriseService.findById(
                    Long.MAX_VALUE)
        );
    }
}