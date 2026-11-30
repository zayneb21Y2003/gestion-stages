package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication
        .UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.*;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.service.*;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class ObservationServiceTest {

    @Autowired
    private IObservationService observationService;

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
    private LivrableRepository livrableRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;

    private Enseignant enseignant;
    private Enseignant autreEnseignant;

    private Stage stage;
    private Progression progression;

    private Livrable livrable1;
    private Livrable livrable2;
    private Livrable livrableGeneral;

    @BeforeEach
    void preparerDonnees() {

        String suffixe = UUID.randomUUID().toString();

        String password =
                passwordEncoder.encode("Test1234!");

        etudiant = etudiantRepos.save(
            new Etudiant(
                "Ali", "Ahmed",
                "etu-" + suffixe + "@example.com",
                password,
                "E-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        autreEtudiant = etudiantRepos.save(
            new Etudiant(
                "Sami", "Mohamed",
                "autre-" + suffixe + "@example.com",
                password,
                "A-" + suffixe,
                "Informatique",
                "3eme annee"
            )
        );

        enseignant = enseignantRepos.save(
            new Enseignant(
                "Ben Ali", "Salah",
                "ens-" + suffixe + "@example.com",
                password,
                "Informatique"
            )
        );

        autreEnseignant = enseignantRepos.save(
            new Enseignant(
                "Trabelsi", "Amine",
                "ens2-" + suffixe + "@example.com",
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

        progression = progressionRepos.save(
            new Progression(
                "Conception UML",
                "Diagrammes termines.",
                stage
            )
        );

        livrable1 = livrableRepos.save(
            new Livrable(
                "Diagramme de classes",
                "Conception UML",
                "https://example.com/classes",
                progression
            )
        );

        livrable2 = livrableRepos.save(
            new Livrable(
                "Diagramme de sequence",
                "Interactions",
                "https://example.com/sequence",
                progression
            )
        );

        livrableGeneral = livrableRepos.save(
            new Livrable(
                "Rapport general",
                "Rapport du stage",
                "https://example.com/rapport",
                stage
            )
        );

        entityManager.flush();

        connecter(enseignant.getEmail(), "ENSEIGNANT");
    }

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

    // Preparation de plusieurs observations

    private void creerObservations() {

        observationService.ajouterGenerale(
                stage.getId(),
                "Respecter le planning.");

        observationService.ajouterSurProgression(
                progression.getId(),
                "Ameliorer la conception.");

        observationService.ajouterSurLivrable(
                livrable1.getId(),
                "Corriger les cardinalites.");

        observationService.ajouterSurLivrable(
                livrable2.getId(),
                "Ajouter les services.");
    }

    // TEST 1 : Observation generale

    @Test
    void ajouterObservationGenerale() {

        Observation observation =
            observationService.ajouterGenerale(
                stage.getId(),
                "Respecter le planning.");

        assertNotNull(observation.getId());

        assertNull(observation.getLivrable());

        assertNull(observation.getProgression());

        assertEquals(
            stage.getId(),
            observation.getStage().getId());

        assertEquals(
            enseignant.getId(),
            observation.getEnseignant().getId());
    }

    // TEST 2 : Observation sur un livrable

    @Test
    void ajouterObservationLivrable() {

        Observation observation =
            observationService.ajouterSurLivrable(
                livrable1.getId(),
                "Corriger les cardinalites.");

        assertNotNull(observation.getId());

        assertEquals(
            livrable1.getId(),
            observation.getLivrable().getId());

        assertNull(observation.getProgression());

        assertEquals(
            stage.getId(),
            observation.getStage().getId());
    }

    // TEST 3 : Observation sur progression en attente

    @Test
    void commenterProgressionEnAttente() {

        Observation observation =
            observationService.ajouterSurProgression(
                progression.getId(),
                "Ameliorer la conception.");

        assertNotNull(observation.getId());

        assertNull(observation.getLivrable());

        assertEquals(
            progression.getId(),
            observation.getProgression().getId());

        assertEquals(
            StatutProgression.EN_ATTENTE,
            progression.getStatut());
    }

    // TEST 4 : Observation sur progression a corriger

    @Test
    void commenterProgressionACorriger() {

        progression.setStatut(
                StatutProgression.A_CORRIGER);

        progressionRepos.saveAndFlush(progression);

        Observation observation =
            observationService.ajouterSurProgression(
                progression.getId(),
                "Verifier les associations.");

        assertNotNull(observation.getId());

        assertEquals(
            StatutProgression.A_CORRIGER,
            progression.getStatut());
    }

    // TEST 5 : Observation apres validation

    @Test
    void commenterProgressionValidee() {

        progression.setStatut(
                StatutProgression.VALIDEE);

        progressionRepos.saveAndFlush(progression);

        Observation observation =
            observationService.ajouterSurProgression(
                progression.getId(),
                "Bon travail.");

        assertNotNull(observation.getId());

        assertEquals(
            StatutProgression.VALIDEE,
            progression.getStatut());
    }

    // TEST 6 : Observations generales uniquement

    @Test
    void consulterObservationsGenerales() {

        creerObservations();

        List<Observation> resultat =
            observationService.findGeneralesByStage(
                stage.getId());

        assertEquals(1, resultat.size());

        assertNull(resultat.get(0).getLivrable());

        assertNull(resultat.get(0).getProgression());
    }

    // TEST 7 : Observations directes de progression

    @Test
    void consulterObservationsDirectesProgression() {

        creerObservations();

        List<Observation> resultat =
            observationService.findDirectesByProgression(
                progression.getId());

        assertEquals(1, resultat.size());

        assertEquals(
            progression.getId(),
            resultat.get(0).getProgression().getId());
    }

    // TEST 8 : Observations directes et indirectes

    @Test
    void consulterToutesObservationsProgression() {

        creerObservations();

        List<Observation> resultat =
            observationService.findToutesByProgression(
                progression.getId());

        assertEquals(3, resultat.size());

        assertEquals(
            3L,
            resultat.stream()
                .map(Observation::getId)
                .distinct()
                .count());

        long directes = resultat.stream()
                .filter(o -> o.getProgression() != null)
                .count();

        long indirectes = resultat.stream()
                .filter(o -> o.getLivrable() != null)
                .count();

        assertEquals(1L, directes);

        assertEquals(2L, indirectes);
    }

    // TEST 9 : Observations directes du livrable

    @Test
    void consulterObservationsDirectesLivrable() {

        creerObservations();

        List<Observation> resultat =
            observationService.findByLivrable(
                livrable1.getId());

        assertEquals(1, resultat.size());

        assertEquals(
            livrable1.getId(),
            resultat.get(0).getLivrable().getId());
    }

    // TEST 10 : Livrable et observations heritees

    @Test
    void consulterToutesObservationsLivrable() {

        creerObservations();

        List<Observation> resultat =
            observationService.findToutesByLivrable(
                livrable1.getId());

        assertEquals(2, resultat.size());

        // Ne pas recuperer les observations de L2

        assertFalse(
            resultat.stream().anyMatch(
                o -> o.getLivrable() != null
                && o.getLivrable().getId()
                        .equals(livrable2.getId())
            )
        );
    }

    // TEST 11 : Livrable sans progression

    @Test
    void consulterLivrableGeneral() {

        creerObservations();

        observationService.ajouterSurLivrable(
                livrableGeneral.getId(),
                "Completer le rapport.");

        List<Observation> resultat =
            observationService.findToutesByLivrable(
                livrableGeneral.getId());

        assertEquals(1, resultat.size());

        assertEquals(
            livrableGeneral.getId(),
            resultat.get(0).getLivrable().getId());
    }

    // TEST 12 : Association tardive d'un livrable

    @Test
    void conserverObservationApresAssociation() {

        Observation ancienne =
            observationService.ajouterSurLivrable(
                livrableGeneral.getId(),
                "Completer le rapport.");

        Long observationId = ancienne.getId();

        observationService.ajouterSurProgression(
                progression.getId(),
                "Verifier la conception.");

        assertEquals(
            1,
            observationService.findToutesByProgression(
                progression.getId()).size());

        // Connexion de l'etudiant

        connecter(etudiant.getEmail(), "ETUDIANT");

        livrableService.associerProgression(
                livrableGeneral.getId(),
                progression.getId());

        entityManager.flush();
        entityManager.clear();

        List<Observation> resultat =
            observationService.findToutesByProgression(
                progression.getId());

        assertEquals(2, resultat.size());

        assertTrue(
            resultat.stream().anyMatch(
                o -> o.getId().equals(observationId)
                && o.getProgression() == null
                && o.getLivrable().getId()
                        .equals(livrableGeneral.getId())
            )
        );

        assertEquals(
            2,
            observationService.findToutesByLivrable(
                livrableGeneral.getId()).size());
    }

    // TEST 13 : Consultation par l'etudiant

    @Test
    void etudiantConsulteObservations() {

        creerObservations();

        connecter(etudiant.getEmail(), "ETUDIANT");

        assertEquals(
            4,
            observationService.findByStage(
                stage.getId()).size());

        assertEquals(
            3,
            observationService.findToutesByProgression(
                progression.getId()).size());

        assertEquals(
            2,
            observationService.findToutesByLivrable(
                livrable1.getId()).size());
    }

    // TEST 14 : Publication interdite pour l'etudiant

    @Test
    void refuserPublicationEtudiant() {

        connecter(etudiant.getEmail(), "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> observationService
                .ajouterSurProgression(
                    progression.getId(),
                    "Observation interdite."));
    }

    // TEST 15 : Enseignant non encadrant

    @Test
    void refuserAutreEnseignant() {

        connecter(
            autreEnseignant.getEmail(),
            "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> observationService
                .ajouterSurLivrable(
                    livrable1.getId(),
                    "Observation interdite."));
    }

    // TEST 16 : Consultation par un autre etudiant

    @Test
    void refuserConsultationAutreEtudiant() {

        connecter(
            autreEtudiant.getEmail(),
            "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> observationService
                .findToutesByProgression(
                    progression.getId()));
    }

    // TEST 17 : Observation vide

    @Test
    void refuserObservationVide() {

        assertThrows(
            BusinessException.class,

            () -> observationService
                .ajouterSurProgression(
                    progression.getId(), "   "));
    }

    // TEST 18 : Observation trop longue

    @Test
    void refuserObservationTropLongue() {

        String contenu = "A".repeat(3001);

        assertThrows(
            BusinessException.class,

            () -> observationService
                .ajouterGenerale(
                    stage.getId(), contenu));
    }

    // TEST 19 : Progression inexistante

    @Test
    void refuserProgressionInexistante() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> observationService
                .ajouterSurProgression(
                    Long.MAX_VALUE,
                    "Observation de test."));
    }
}