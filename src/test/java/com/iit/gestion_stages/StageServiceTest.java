package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import com.iit.gestion_stages.model.enums.*;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.service.IStageService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class StageServiceTest {

    @Autowired
    private IStageService stageService;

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
    private ReunionRepository reunionRepos;

    @Autowired
    private ProgressionRepository progressionRepos;

    @Autowired
    private LivrableRepository livrableRepos;

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Administrateur admin;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;

    private Enseignant enseignant;
    private Enseignant autreEnseignant;

    private Entreprise entreprise;
    private Entreprise autreEntreprise;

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

        autreEtudiant = etudiantRepos.save(
            new Etudiant(
                "Sami",
                "Mohamed",
                "etu2-" + suffixe + "@example.com",
                password,
                "A-" + suffixe,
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

        autreEnseignant = enseignantRepos.save(
            new Enseignant(
                "Trabelsi",
                "Amine",
                "ens2-" + suffixe + "@example.com",
                password,
                "Informatique"
            )
        );

        entreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact-" + suffixe + "@example.com",
                "74123456"
            )
        );

        autreEntreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test 2",
                "Tunis",
                "contact2-" + suffixe + "@example.com",
                "71123456"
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

    // Preparation des donnees du stage

    private Stage creerDonneesStage() {

        Stage stage = new Stage();

        stage.setSujet(
                "Application de gestion des stages");

        stage.setDescription(
                "Developpement Spring Boot et Angular");

        stage.setDateDebut(
                LocalDate.now().plusDays(1));

        stage.setDateFin(
                LocalDate.now().plusMonths(5));

        return stage;
    }

    // Creation d'un stage via le service

    private Stage creerStage() {

        return stageService.create(
                creerDonneesStage(),
                etudiant.getId(),
                entreprise.getId());
    }

    // Creation avec affectation d'un encadrant

    private Stage creerStageAvecEncadrant() {

        Stage stage = creerStage();

        stageService.affecterEncadrant(
                stage.getId(),
                enseignant.getId());

        return stageRepos.findById(stage.getId())
                .orElseThrow();
    }

    // TEST 1 : Creation par l'administrateur

    @Test
    void creerStageAdministrateur() {

        Stage stage = creerStage();

        assertNotNull(stage.getId());

        assertEquals(
                StatutStage.PLANIFIE,
                stage.getStatut());

        assertEquals(
                etudiant.getId(),
                stage.getEtudiant().getId());

        assertEquals(
                entreprise.getId(),
                stage.getEntreprise().getId());

        assertNull(stage.getEnseignant());

        entityManager.flush();
        entityManager.clear();

        assertTrue(
                stageRepos.existsById(stage.getId()));
    }

    // TEST 2 : Affectation d'un encadrant

    @Test
    void affecterEncadrant() {

        Stage stage = creerStage();

        stageService.affecterEncadrant(
                stage.getId(),
                enseignant.getId());

        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos
                .findById(stage.getId())
                .orElseThrow();

        assertEquals(
                enseignant.getId(),
                resultat.getEnseignant().getId());
    }

    // TEST 3 : Changement de l'encadrant

    @Test
    void changerEncadrant() {

        Stage stage = creerStageAvecEncadrant();

        stageService.affecterEncadrant(
                stage.getId(),
                autreEnseignant.getId());

        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos
                .findById(stage.getId())
                .orElseThrow();

        assertEquals(
                autreEnseignant.getId(),
                resultat.getEnseignant().getId());
    }

    // TEST 4 : Modification d'un stage

    @Test
    void modifierStage() {

        Stage stage = creerStage();

        Stage modification = creerDonneesStage();

        modification.setSujet(
                "Application de suivi des PFE");

        modification.setDescription(
                "Nouvelle description du stage");

        Stage resultat = stageService.update(
                stage.getId(),
                modification,
                autreEntreprise.getId());

        assertEquals(
                stage.getId(),
                resultat.getId());

        assertEquals(
                "Application de suivi des PFE",
                resultat.getSujet());

        assertEquals(
                autreEntreprise.getId(),
                resultat.getEntreprise().getId());

        // L'etudiant reste le meme

        assertEquals(
                etudiant.getId(),
                resultat.getEtudiant().getId());
    }

    // TEST 5 : Demarrage du stage

    @Test
    void demarrerStage() {

        Stage stage = creerStageAvecEncadrant();

        stageService.changerStatut(
                stage.getId(),
                StatutStage.EN_COURS);

        entityManager.flush();
        entityManager.clear();

        assertEquals(
                StatutStage.EN_COURS,
                stageRepos.findById(stage.getId())
                    .orElseThrow()
                    .getStatut());
    }

    // TEST 6 : Terminer le stage

    @Test
    void terminerStage() {

        Stage stage = creerStageAvecEncadrant();

        stageService.changerStatut(
                stage.getId(),
                StatutStage.EN_COURS);

        stageService.changerStatut(
                stage.getId(),
                StatutStage.TERMINE);

        entityManager.flush();
        entityManager.clear();

        assertEquals(
                StatutStage.TERMINE,
                stageRepos.findById(stage.getId())
                    .orElseThrow()
                    .getStatut());
    }

    // TEST 7 : Annuler un stage planifie

    @Test
    void annulerStagePlanifie() {

        Stage stage = creerStage();

        stageService.changerStatut(
                stage.getId(),
                StatutStage.ANNULE);

        entityManager.flush();

        assertEquals(
                StatutStage.ANNULE,
                stageRepos.findById(stage.getId())
                    .orElseThrow()
                    .getStatut());
    }

    // TEST 8 : Annuler un stage en cours

    @Test
    void annulerStageEnCours() {

        Stage stage = creerStageAvecEncadrant();

        stageService.changerStatut(
                stage.getId(),
                StatutStage.EN_COURS);

        stageService.changerStatut(
                stage.getId(),
                StatutStage.ANNULE);

        entityManager.flush();

        assertEquals(
                StatutStage.ANNULE,
                stageRepos.findById(stage.getId())
                    .orElseThrow()
                    .getStatut());
    }

    // TEST 9 : Transition de statut interdite

    @Test
    void refuserTransitionInvalide() {

        Stage stage = creerStage();

        assertThrows(
            BusinessException.class,

            () -> stageService.changerStatut(
                    stage.getId(),
                    StatutStage.TERMINE)
        );
    }

    // TEST 10 : Refuser la reouverture
    // d'un stage termine

    @Test
    void refuserReouvertureStageTermine() {

        Stage stage = creerStageAvecEncadrant();

        stageService.changerStatut(
                stage.getId(),
                StatutStage.EN_COURS);

        stageService.changerStatut(
                stage.getId(),
                StatutStage.TERMINE);

        assertThrows(
            BusinessException.class,

            () -> stageService.changerStatut(
                    stage.getId(),
                    StatutStage.EN_COURS)
        );
    }

    // TEST 11 : Suppression d'un stage vide

    @Test
    void supprimerStageVide() {

        Stage stage = creerStage();

        Long stageId = stage.getId();

        stageService.delete(stageId);

        entityManager.flush();
        entityManager.clear();

        assertFalse(
                stageRepos.existsById(stageId));

        // L'etudiant et l'entreprise sont conserves

        assertTrue(
                etudiantRepos.existsById(
                    etudiant.getId()));

        assertTrue(
                entrepriseRepos.existsById(
                    entreprise.getId()));
    }

    // TEST 12 : Suppression avec reunion

    @Test
    void refuserSuppressionAvecReunion() {

        Stage stage = creerStageAvecEncadrant();

        Reunion reunion = new Reunion(
                LocalDateTime.now().plusDays(7),
                "Reunion de suivi",
                stage);

        reunionRepos.saveAndFlush(reunion);

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> stageService.delete(
                    stage.getId())
        );
    }

    // TEST 13 : Suppression avec progression

    @Test
    void refuserSuppressionAvecProgression() {

        Stage stage = creerStage();

        Progression progression = new Progression(
                "Conception UML",
                "Diagrammes termines",
                stage);

        progressionRepos.saveAndFlush(progression);

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> stageService.delete(
                    stage.getId())
        );
    }

    // TEST 14 : Suppression avec livrable

    @Test
    void refuserSuppressionAvecLivrable() {

        Stage stage = creerStage();

        Livrable livrable = new Livrable(
                "Rapport du stage",
                "Rapport general",
                "https://example.com/rapport",
                stage);

        livrableRepos.saveAndFlush(livrable);

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> stageService.delete(
                    stage.getId())
        );
    }

    // TEST 15 : Suppression avec observation

    @Test
    void refuserSuppressionAvecObservation() {

        Stage stage = creerStageAvecEncadrant();

        Observation observation = new Observation(
                "Respecter le planning.",
                stage,
                enseignant);

        observationRepos.saveAndFlush(observation);

        entityManager.clear();

        assertThrows(
            BusinessException.class,

            () -> stageService.delete(
                    stage.getId())
        );
    }

    // TEST 16 : Creation interdite pour etudiant

    @Test
    void refuserCreationEtudiant() {

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.create(
                    creerDonneesStage(),
                    etudiant.getId(),
                    entreprise.getId())
        );
    }

    // TEST 17 : Affectation interdite pour enseignant

    @Test
    void refuserAffectationEnseignant() {

        Stage stage = creerStageAvecEncadrant();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.affecterEncadrant(
                    stage.getId(),
                    autreEnseignant.getId())
        );
    }

    // TEST 18 : Changement de statut par etudiant

    @Test
    void refuserChangementStatutEtudiant() {

        Stage stage = creerStageAvecEncadrant();

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.changerStatut(
                    stage.getId(),
                    StatutStage.EN_COURS)
        );
    }

    // TEST 19 : Consultation par etudiant

    @Test
    void consulterStagesEtudiant() {

        Stage stage = creerStage();

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertEquals(
                stage.getId(),
                stageService.findById(
                    stage.getId()).getId());

        assertEquals(
                1,
                stageService.findByEtudiant(
                    etudiant.getId()).size());
    }

    // TEST 20 : Consultation par encadrant

    @Test
    void consulterStagesEnseignant() {

        Stage stage = creerStageAvecEncadrant();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertEquals(
                stage.getId(),
                stageService.findById(
                    stage.getId()).getId());

        assertEquals(
                1,
                stageService.findByEnseignant(
                    enseignant.getId()).size());
    }

    // TEST 21 : Consultation par autre etudiant

    @Test
    void refuserConsultationAutreEtudiant() {

        Stage stage = creerStage();

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.findById(
                    stage.getId())
        );
    }

    // TEST 22 : Consultation par autre enseignant

    @Test
    void refuserConsultationAutreEnseignant() {

        Stage stage = creerStageAvecEncadrant();

        connecter(
                autreEnseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.findById(
                    stage.getId())
        );
    }

    // TEST 23 : Stage sans sujet

    @Test
    void refuserStageSansSujet() {

        Stage stage = creerDonneesStage();

        stage.setSujet("   ");

        assertThrows(
            BusinessException.class,

            () -> stageService.create(
                    stage,
                    etudiant.getId(),
                    entreprise.getId())
        );
    }

    // TEST 24 : Dates incoherentes

    @Test
    void refuserDatesInvalides() {

        Stage stage = creerDonneesStage();

        stage.setDateDebut(
                LocalDate.now().plusMonths(6));

        stage.setDateFin(
                LocalDate.now().plusMonths(2));

        assertThrows(
            BusinessException.class,

            () -> stageService.create(
                    stage,
                    etudiant.getId(),
                    entreprise.getId())
        );
    }

    // TEST 25 : Etudiant inexistant

    @Test
    void refuserEtudiantInexistant() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> stageService.create(
                    creerDonneesStage(),
                    Long.MAX_VALUE,
                    entreprise.getId())
        );
    }
}