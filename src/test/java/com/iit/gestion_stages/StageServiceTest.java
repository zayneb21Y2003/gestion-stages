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

    // Preparation via le nouveau cycle de vie.
    private Stage creerStageEnCours() {
        connecter(admin.getEmail(), "ADMIN");
        Stage stage = creerStageAvecEncadrant();
        connecter(enseignant.getEmail(), "ENSEIGNANT");
        return stageService.accepterEncadrement(stage.getId());
    }

    private Stage creerStageTermine() {
        Stage stage = creerStageEnCours();
        Progression progression = new Progression(
                "Conception UML", "Diagrammes termines", stage);
        progression.setStatut(StatutProgression.VALIDEE);
        progressionRepos.saveAndFlush(progression);

        // Recharger la collection inverse depuis la base.
        Long id = stage.getId();
        entityManager.clear();
        return stageService.validerStage(id);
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
        assertNull(stage.getDateSoutenance());
        assertEquals(StatutSoutenance.NON_PLANIFIEE,
                stage.getStatutSoutenance());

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
        assertEquals(StatutStage.PLANIFIE, resultat.getStatut());
    }

    // TEST 3 : Changement de l'encadrant

    @Test
    void changerEncadrant() {
        Stage stage = creerStageAvecEncadrant();
        Long id = stage.getId();

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        Stage refuse = stageService.refuserEncadrement(id);
        assertEquals(StatutStage.PLANIFIE, refuse.getStatut());
        assertNull(refuse.getEnseignant());

        connecter(admin.getEmail(), "ADMIN");
        stageService.affecterEncadrant(id, autreEnseignant.getId());

        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos.findById(id).orElseThrow();
        assertEquals(autreEnseignant.getId(),
                resultat.getEnseignant().getId());
        assertEquals(StatutStage.PLANIFIE, resultat.getStatut());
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
        Stage stage = creerStageEnCours();
        Long id = stage.getId();

        entityManager.flush();
        entityManager.clear();

        assertEquals(StatutStage.EN_COURS,
                stageRepos.findById(id).orElseThrow().getStatut());
    }

    // TEST 6 : Terminer le stage

    @Test
    void terminerStage() {
        Stage stage = creerStageTermine();
        Long id = stage.getId();

        entityManager.flush();
        entityManager.clear();

        assertEquals(StatutStage.TERMINE,
                stageRepos.findById(id).orElseThrow().getStatut());
    }

    // TEST 7 : Annuler un stage planifie

    @Test
    void annulerStagePlanifie() {

        Stage stage = creerStage();

        stageService.annulerStage(stage.getId());

        entityManager.flush();

        assertEquals(
                StatutStage.ANNULE,
                stageRepos.findById(stage.getId())
                    .orElseThrow()
                    .getStatut());
    }

    // TEST 8 : Interdire l’annulation d’un stage en cours

    @Test
    void refuserAnnulationStageEnCours() {
        Stage stage = creerStageEnCours();
        connecter(admin.getEmail(), "ADMIN");

        assertThrows(BusinessException.class,
                () -> stageService.annulerStage(stage.getId()));
        assertEquals(StatutStage.EN_COURS, stage.getStatut());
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
        Stage stage = creerStageTermine();
        assertThrows(BusinessException.class,
                () -> stageService.accepterEncadrement(stage.getId()));
        assertEquals(StatutStage.TERMINE, stage.getStatut());
    }

    // TEST 11 : Suppression d'un stage vide

    @Test
    void supprimerStageVide() {

        Stage stage = creerStage();

        Long stageId = stage.getId();
        assertNull(stage.getDateSoutenance());
        assertEquals(StatutSoutenance.NON_PLANIFIEE,
                stage.getStatutSoutenance());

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

    // Tests complementaires du nouveau cycle de vie.

    @Test
    void refuserReaffectationAvantDecision() {
        Stage stage = creerStageAvecEncadrant();
        assertThrows(BusinessException.class,
                () -> stageService.affecterEncadrant(
                        stage.getId(), autreEnseignant.getId()));
        assertEquals(enseignant.getId(), stage.getEnseignant().getId());
    }

    @Test
    void refuserAcceptationAutreEnseignant() {
        Stage stage = creerStageAvecEncadrant();
        connecter(autreEnseignant.getEmail(), "ENSEIGNANT");
        assertThrows(ForbiddenOperationException.class,
                () -> stageService.accepterEncadrement(stage.getId()));
    }

    @Test
    void refuserAcceptationAdministrateur() {
        Stage stage = creerStageAvecEncadrant();
        assertThrows(ForbiddenOperationException.class,
                () -> stageService.accepterEncadrement(stage.getId()));
    }

    @Test
    void refuserValidationSansProgression() {
        Stage stage = creerStageEnCours();
        assertThrows(BusinessException.class,
                () -> stageService.validerStage(stage.getId()));
    }

    @Test
    void refuserValidationProgressionEnAttente() {
        verifierRefusValidation(StatutProgression.EN_ATTENTE);
    }

    @Test
    void refuserValidationProgressionACorriger() {
        verifierRefusValidation(StatutProgression.A_CORRIGER);
    }

    private void verifierRefusValidation(StatutProgression statut) {
        Stage stage = creerStageEnCours();
        Progression validee = new Progression(
                "UML", "Diagrammes termines", stage);
        validee.setStatut(StatutProgression.VALIDEE);
        progressionRepos.save(validee);
        Progression restante = new Progression(
                "Implementation", "Travail restant", stage);
        restante.setStatut(statut);
        progressionRepos.saveAndFlush(restante);
        Long id = stage.getId();
        entityManager.clear();

        assertThrows(BusinessException.class,
                () -> stageService.validerStage(id));
    }

    @Test
    void refuserValidationAdministrateur() {
        Stage stage = creerStageEnCours();
        connecter(admin.getEmail(), "ADMIN");
        assertThrows(ForbiddenOperationException.class,
                () -> stageService.validerStage(stage.getId()));
    }

    @Test
    void interrompreStageEnCours() {
        Stage stage = creerStageEnCours();
        Long id = stage.getId();
        Progression progression = new Progression(
                "Conception UML", "Travail en cours", stage);
        progressionRepos.saveAndFlush(progression);
        Long progressionId = progression.getId();

        connecter(admin.getEmail(), "ADMIN");
        stageService.interrompreStage(id);
        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos.findById(id).orElseThrow();
        assertEquals(StatutStage.INTERROMPU, resultat.getStatut());
        assertEquals(enseignant.getId(), resultat.getEnseignant().getId());
        assertEquals(etudiant.getId(), resultat.getEtudiant().getId());
        assertTrue(progressionRepos.existsById(progressionId));
    }

    @Test
    void refuserInterruptionStageTermine() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");
        assertThrows(BusinessException.class,
                () -> stageService.interrompreStage(stage.getId()));
    }

    @Test
    void refuserInterruptionParEnseignant() {
        Stage stage = creerStageEnCours();
        assertThrows(ForbiddenOperationException.class,
                () -> stageService.interrompreStage(stage.getId()));
    }

    @Test
    void refuserSuppressionStageInterrompu() {
        Stage stage = creerStageEnCours();
        connecter(admin.getEmail(), "ADMIN");
        stageService.interrompreStage(stage.getId());
        assertThrows(BusinessException.class,
                () -> stageService.delete(stage.getId()));
    }

    @Test
    void programmerSoutenanceStageTermine() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");
        LocalDateTime date = LocalDateTime.now().plusDays(7).withNano(0);
        Long id = stage.getId();
        stageService.programmerSoutenance(id, date);
        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos.findById(id).orElseThrow();
        assertEquals(StatutStage.TERMINE, resultat.getStatut());
        assertEquals(StatutSoutenance.PLANIFIEE,
                resultat.getStatutSoutenance());
        assertEquals(date, resultat.getDateSoutenance());
    }

    @Test
    void refuserSoutenanceStageNonTermine() {
        Stage stage = creerStageEnCours();
        connecter(admin.getEmail(), "ADMIN");
        assertThrows(BusinessException.class,
                () -> stageService.programmerSoutenance(
                        stage.getId(), LocalDateTime.now().plusDays(7)));
    }

    @Test
    void refuserSoutenanceDatePassee() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");
        assertThrows(BusinessException.class,
                () -> stageService.programmerSoutenance(
                        stage.getId(), LocalDateTime.now().minusDays(1)));
    }

    @Test
    void refuserProgrammationParEnseignant() {
        Stage stage = creerStageTermine();
        assertThrows(ForbiddenOperationException.class,
                () -> stageService.programmerSoutenance(
                        stage.getId(), LocalDateTime.now().plusDays(7)));
    }

    @Test
    void annulerEtReprogrammerSoutenance() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");
        LocalDateTime premiereDate = LocalDateTime.now().plusDays(7).withNano(0);
        LocalDateTime nouvelleDate = premiereDate.plusDays(2);
        stageService.programmerSoutenance(stage.getId(), premiereDate);
        Stage annule = stageService.annulerSoutenance(stage.getId());
        assertEquals(StatutSoutenance.ANNULEE, annule.getStatutSoutenance());
        assertEquals(premiereDate, annule.getDateSoutenance());

        Stage reprogramme = stageService.programmerSoutenance(
                stage.getId(), nouvelleDate);
        assertEquals(StatutSoutenance.PLANIFIEE, reprogramme.getStatutSoutenance());
        assertEquals(nouvelleDate, reprogramme.getDateSoutenance());
    }

    @Test
    void refuserConfirmationSoutenanceFuture() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");
        stageService.programmerSoutenance(
                stage.getId(), LocalDateTime.now().plusDays(7));
        assertThrows(BusinessException.class,
                () -> stageService.confirmerSoutenance(stage.getId()));
    }

    @Test
    void confirmerSoutenanceRealisee() {
        Stage stage = creerStageTermine();
        connecter(admin.getEmail(), "ADMIN");

        // Fixture : simuler une soutenance planifiee dans le passe,
        // sans attendre la date ni contourner les regles du service en production.
        stage.setDateSoutenance(LocalDateTime.now().minusDays(1).withNano(0));
        stage.setStatutSoutenance(StatutSoutenance.PLANIFIEE);
        stageRepos.saveAndFlush(stage);

        Long id = stage.getId();
        stageService.confirmerSoutenance(id);
        entityManager.flush();
        entityManager.clear();

        Stage resultat = stageRepos.findById(id).orElseThrow();
        assertEquals(StatutSoutenance.REALISEE, resultat.getStatutSoutenance());
        assertEquals(StatutStage.TERMINE, resultat.getStatut());
    }
}
