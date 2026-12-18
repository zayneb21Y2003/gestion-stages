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
import com.iit.gestion_stages.service.ILivrableService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class LivrableServiceTest {

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private ProgressionRepository progressionRepos;

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;
    private Enseignant enseignant;

    private Stage stage;
    private Stage autreStage;

    private Progression progression;
    private Progression autreProgression;

    // Preparation des donnees avant chaque test

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String password =
                passwordEncoder.encode("Test1234!");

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
                "autre-" + suffixe + "@example.com",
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

        Entreprise entreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact@example.com",
                "74123456"
            )
        );

        stage = new Stage(
                "Application Spring Boot",
                "Stage de developpement",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                etudiant,
                entreprise
        );

        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);

        stage = stageRepos.save(stage);

        autreStage = stageRepos.save(
            new Stage(
                "Application Angular",
                "Autre stage",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                autreEtudiant,
                entreprise
            )
        );

        progression = progressionRepos.save(
            new Progression(
                "Conception UML",
                "Diagrammes termines.",
                stage
            )
        );

        autreProgression = progressionRepos.save(
            new Progression(
                "Developpement Angular",
                "Interface terminee.",
                autreStage
            )
        );

        entityManager.flush();

        connecter(etudiant.getEmail(), "ETUDIANT");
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

    // Preparation d'un livrable valide

    private Livrable creerDonneesLivrable() {

        Livrable livrable = new Livrable();

        livrable.setTitre("Diagramme UML");

        livrable.setDescription(
                "Diagramme de classes du projet");

        livrable.setLien(
                "https://example.com/uml");

        return livrable;
    }

    // Nettoyage du contexte de securite

    @AfterEach
    void deconnecter() {

        SecurityContextHolder.clearContext();
    }

    // TEST 1 : Depot d'un livrable general

    @Test
    void deposerLivrableGeneral() {

        Livrable resultat = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        assertNotNull(resultat.getId());

        assertNull(resultat.getProgression());

        entityManager.flush();
        entityManager.clear();

        assertEquals(
            1,
            livrableService
                .findGenerauxByStage(stage.getId())
                .size()
        );
    }

    // TEST 2 : Depot avec progression

    @Test
    void deposerLivrableAvecProgression() {

        Livrable resultat = livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        assertNotNull(resultat.getId());

        assertEquals(
                progression.getId(),
                resultat.getProgression().getId());

        assertEquals(
                stage.getId(),
                resultat.getStage().getId());

        entityManager.flush();
        entityManager.clear();

        assertEquals(
            1,
            livrableService
                .findByProgression(progression.getId())
                .size()
        );
    }

    // TEST 3 : Plusieurs livrables pour une progression

    @Test
    void associerPlusieursLivrables() {

        livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        Livrable deuxieme = creerDonneesLivrable();

        deuxieme.setTitre("Rapport de conception");

        livrableService.deposer(
                stage.getId(),
                progression.getId(),
                deuxieme);

        assertEquals(
            2,
            livrableService
                .findByProgression(progression.getId())
                .size()
        );
    }

    // TEST 4 : Progression d'un autre stage

    @Test
    void refuserProgressionAutreStage() {

        assertThrows(
            BusinessException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    autreProgression.getId(),
                    creerDonneesLivrable())
        );
    }

    // TEST 5 : Progression deja validee

    @Test
    void refuserProgressionValidee() {

        progression.setStatut(
                StatutProgression.VALIDEE);

        progressionRepos.saveAndFlush(progression);

        assertThrows(
            BusinessException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    progression.getId(),
                    creerDonneesLivrable())
        );
    }

    // TEST 6 : Progression a corriger

    @Test
    void autoriserLivrableCorrige() {

        progression.setStatut(
                StatutProgression.A_CORRIGER);

        progressionRepos.saveAndFlush(progression);

        Livrable resultat = livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        assertNotNull(resultat.getId());

        assertEquals(
                progression.getId(),
                resultat.getProgression().getId());

        assertEquals(
        		StatutProgression.EN_ATTENTE,
                progression.getStatut());
    }

    // TEST 7 : Etudiant non proprietaire

    @Test
    void refuserAutreEtudiant() {

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    progression.getId(),
                    creerDonneesLivrable())
        );
    }

    // TEST 8 : Consultation par l'encadrant

    @Test
    void enseignantConsulteLivrablesProgression() {

        livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertEquals(
            1,
            livrableService
                .findByProgression(progression.getId())
                .size()
        );
    }

    // TEST 9 : Depot interdit pour l'enseignant

    @Test
    void enseignantNePeutPasDeposer() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    progression.getId(),
                    creerDonneesLivrable())
        );
    }

    // TEST 10 : Livrable sans contenu

    @Test
    void refuserLivrableVide() {

        Livrable vide = new Livrable();

        vide.setTitre("Document vide");

        assertThrows(
            BusinessException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    progression.getId(),
                    vide)
        );
    }

    // TEST 11 : Lien invalide

    @Test
    void refuserLienInvalide() {

        Livrable livrable = creerDonneesLivrable();

        livrable.setLien("javascript:alert(1)");

        assertThrows(
            BusinessException.class,

            () -> livrableService.deposer(
                    stage.getId(),
                    progression.getId(),
                    livrable)
        );
    }

    // TEST 12 : Associer un livrable deja publie

    @Test
    void associerLivrableExistant() {

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        Long livrableId = livrable.getId();

        assertNull(livrable.getProgression());

        Livrable resultat =
                livrableService.associerProgression(
                        livrableId,
                        progression.getId());

        assertEquals(livrableId, resultat.getId());

        assertEquals(
                progression.getId(),
                resultat.getProgression().getId());

        entityManager.flush();
        entityManager.clear();

        assertEquals(
            1,
            livrableService
                .findByProgression(progression.getId())
                .size()
        );
    }

    // TEST 13 : Conservation des observations

    @Test
    void conserverObservationsApresAssociation() {

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        Observation observation = new Observation(
                "Corriger le diagramme UML.",
                livrable,
                enseignant);

        observationRepos.saveAndFlush(observation);

        Long observationId = observation.getId();

        Long livrableId = livrable.getId();

        // Avant l'association

        assertEquals(
            0,
            observationRepos
                .findByLivrable_Progression_Id(
                    progression.getId())
                .size()
        );

        livrableService.associerProgression(
                livrableId,
                progression.getId());

        entityManager.flush();
        entityManager.clear();

        // Apres l'association

        assertEquals(
            1,
            observationRepos
                .findByLivrable_Progression_Id(
                    progression.getId())
                .size()
        );

        Observation resultat = observationRepos
                .findById(observationId)
                .orElseThrow();

        assertEquals(
                livrableId,
                resultat.getLivrable().getId());

        assertNull(resultat.getProgression());

        assertEquals(
                progression.getId(),
                resultat.getLivrable()
                        .getProgression().getId());

        assertEquals(
            1,
            observationRepos
                .findByStageId(stage.getId())
                .size()
        );
    }

    // TEST 14 : Association entre deux stages differents

    @Test
    void refuserAssociationAutreStage() {

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        assertThrows(
            BusinessException.class,

            () -> livrableService.associerProgression(
                    livrable.getId(),
                    autreProgression.getId())
        );
    }

    // TEST 15 : Association a une progression validee

    @Test
    void refuserAssociationProgressionValidee() {

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        progression.setStatut(
                StatutProgression.VALIDEE);

        progressionRepos.saveAndFlush(progression);

        assertThrows(
            BusinessException.class,

            () -> livrableService.associerProgression(
                    livrable.getId(),
                    progression.getId())
        );
    }

    // TEST 16 : Retrait d'une progression validee

    @Test
    void refuserChangementProgressionValidee() {

        Progression nouvelleProgression =
                progressionRepos.save(
                    new Progression(
                        "Deuxieme progression",
                        "Nouvelle declaration",
                        stage));

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        progression.setStatut(
                StatutProgression.VALIDEE);

        progressionRepos.saveAndFlush(progression);

        assertThrows(
            BusinessException.class,

            () -> livrableService.associerProgression(
                    livrable.getId(),
                    nouvelleProgression.getId())
        );
    }

    // TEST 17 : Changement de progression non validee

    @Test
    void changerProgressionNonValidee() {

        Progression nouvelleProgression =
                progressionRepos.save(
                    new Progression(
                        "Nouvelle conception",
                        "Modification de la conception",
                        stage));

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                progression.getId(),
                creerDonneesLivrable());

        Livrable resultat =
                livrableService.associerProgression(
                    livrable.getId(),
                    nouvelleProgression.getId());

        assertEquals(
                nouvelleProgression.getId(),
                resultat.getProgression().getId());

        entityManager.flush();
        entityManager.clear();

        assertEquals(
            0,
            livrableService
                .findByProgression(progression.getId())
                .size()
        );

        assertEquals(
            1,
            livrableService
                .findByProgression(
                    nouvelleProgression.getId())
                .size()
        );
    }

    // TEST 18 : Association par un autre etudiant

    @Test
    void refuserAssociationParAutreEtudiant() {

        Livrable livrable = livrableService.deposer(
                stage.getId(),
                creerDonneesLivrable());

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> livrableService.associerProgression(
                    livrable.getId(),
                    progression.getId())
        );
    }

    // Recharger depuis MySQL pour verifier la persistance effective.
    private Progression relireProgression(Long id) {
        entityManager.flush();
        entityManager.clear();
        return progressionRepos.findById(id).orElseThrow();
    }

    @Test
    void resoumettreProgressionLorsDepotAssocie() {
        Long id = progression.getId();
        Long stageId = stage.getId();
        LocalDateTime ancienneDate = LocalDateTime.of(2020, 1, 1, 10, 0);
        progression.setStatut(StatutProgression.A_CORRIGER);
        progression.setDateDerniereModification(ancienneDate);
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();

        Livrable resultat = livrableService.deposer(
                stageId, id, creerDonneesLivrable());
        assertNotNull(resultat.getId());
        assertEquals(id, resultat.getProgression().getId());

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.EN_ATTENTE, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertNotNull(apres.getDateDerniereModification());
        assertTrue(apres.getDateDerniereModification().isAfter(ancienneDate));
    }

    @Test
    void resoumettreProgressionLorsAssociationExistante() {
        Long id = progression.getId();
        progression.setStatut(StatutProgression.A_CORRIGER);
        progressionRepos.saveAndFlush(progression);

        Long livrableId = livrableService.deposer(
                stage.getId(), creerDonneesLivrable()).getId();
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();
        assertNull(avant.getDateDerniereModification());
        assertEquals(StatutProgression.A_CORRIGER, avant.getStatut());

        Livrable resultat = livrableService.associerProgression(livrableId, id);
        assertEquals(livrableId, resultat.getId());
        assertEquals(id, resultat.getProgression().getId());

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.EN_ATTENTE, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertNotNull(apres.getDateDerniereModification());
    }

    @Test
    void nePasResoumettreLorsAssociationIdentique() {
        Long id = progression.getId();
        Long livrableId = livrableService.deposer(
                stage.getId(), id, creerDonneesLivrable()).getId();

        Progression avant = relireProgression(id);
        avant.setStatut(StatutProgression.A_CORRIGER);
        avant.setDateDerniereModification(LocalDateTime.of(2020, 1, 1, 10, 0));
        avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();
        LocalDateTime modification = avant.getDateDerniereModification();
        assertNotNull(modification);

        livrableService.associerProgression(livrableId, id);

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.A_CORRIGER, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertEquals(modification, apres.getDateDerniereModification());
    }

    @Test
    void conserverProgressionLorsDepotGeneral() {
        Long id = progression.getId();
        Long autreId = autreProgression.getId();
        Long stageId = stage.getId();
        LocalDateTime ancienneDate = LocalDateTime.of(2020, 1, 1, 10, 0);
        progression.setStatut(StatutProgression.A_CORRIGER);
        progression.setDateDerniereModification(ancienneDate);
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();

        Livrable resultat = livrableService.deposer(stageId, creerDonneesLivrable());
        assertNull(resultat.getProgression());

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.A_CORRIGER, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertEquals(ancienneDate, apres.getDateDerniereModification());

        Progression autre = progressionRepos.findById(autreId).orElseThrow();
        assertEquals(StatutProgression.EN_ATTENTE, autre.getStatut());
        assertNull(autre.getDateDerniereModification());
    }
}
