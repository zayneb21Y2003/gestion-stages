package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.*;
import com.iit.gestion_stages.repository.*;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class PersistanceTest {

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
    private EntityManager entityManager;

    @Test
    void testerPersistanceComplete() {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = encoder.encode("Test1234!");
        String suffixe = UUID.randomUUID().toString();

        // 1. Creation d'un administrateur

        Administrateur admin = new Administrateur(
                "Ben Ali",
                "Ahmed",
                "admin-" + suffixe + "@example.com",
                password
        );

        utilisateurRepos.save(admin);

        // 2. Creation d'un etudiant

        Etudiant etudiant = new Etudiant(
                "Ben Salah",
                "Ali",
                "etudiant-" + suffixe + "@example.com",
                password,
                "E-" + suffixe,
                "Informatique",
                "3eme annee"
        );

        etudiantRepos.save(etudiant);

        // 3. Creation d'un enseignant

        Enseignant enseignant = new Enseignant(
                "Trabelsi",
                "Mohamed",
                "enseignant-" + suffixe + "@example.com",
                password,
                "Developpement logiciel"
        );

        enseignantRepos.save(enseignant);

        // 4. Creation d'une entreprise

        Entreprise entreprise = new Entreprise(
                "Tech Solutions",
                "Sfax",
                "contact@example.com",
                "74123456"
        );

        entrepriseRepos.save(entreprise);

        // 5. Creation d'un stage

        Stage stage = new Stage(
                "Developpement d'une application web",
                "Application Spring Boot et Angular",
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                etudiant,
                entreprise
        );

        assertEquals(
                StatutStage.PLANIFIE,
                stage.getStatut());

        // 6. Affectation de l'encadrant

        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);

        stageRepos.save(stage);

        // 7. Planification d'une reunion

        Reunion reunion = new Reunion(
                LocalDateTime.of(2027, 2, 15, 10, 0),
                "Suivi de la conception UML",
                stage
        );

        reunionRepos.save(reunion);

        // 8. Creation d'une progression

        Progression progression = new Progression(
                "Conception UML",
                "Les diagrammes UML sont termines.",
                stage
        );

        progressionRepos.save(progression);

        assertEquals(
                StatutProgression.EN_ATTENTE,
                progression.getStatut());

        // 9. Depot d'un livrable general

        Livrable livrableGeneral = new Livrable(
                "Rapport du stage",
                "Rapport general",
                "https://example.com/rapport",
                stage
        );

        livrableRepos.save(livrableGeneral);

        // 10. Depot d'un livrable associe
        // directement a une progression

        Livrable livrable1 = new Livrable(
                "Diagramme de classes",
                "Diagramme UML du projet",
                "https://example.com/classes",
                progression
        );

        livrableRepos.save(livrable1);

        // 11. Depot d'un livrable sans progression

        Livrable livrable2 = new Livrable(
                "Diagramme de sequence",
                "Interactions entre les composants",
                "https://example.com/sequence",
                stage
        );

        livrableRepos.save(livrable2);

        // 12. Observation generale sur le stage

        Observation observationGenerale =
                new Observation(
                        "Respecter le planning du stage.",
                        stage,
                        enseignant
                );

        observationRepos.save(observationGenerale);

        // 13. Observation directe sur la progression

        Observation observationProgression =
                new Observation(
                        "Revoir la conception globale.",
                        progression,
                        enseignant
                );

        observationRepos.save(observationProgression);

        // 14. Observation directe sur le livrable 1

        Observation observationLivrable1 =
                new Observation(
                        "Corriger les cardinalites UML.",
                        livrable1,
                        enseignant
                );

        observationRepos.save(observationLivrable1);

        // 15. Observation sur le livrable 2
        // avant son association a la progression

        Observation observationLivrable2 =
                new Observation(
                        "Ajouter les interactions manquantes.",
                        livrable2,
                        enseignant
                );

        observationRepos.save(observationLivrable2);

        entityManager.flush();

        // Verifier que livrable2 n'est pas encore associe

        assertNull(livrable2.getProgression());

        assertEquals(
                1,
                observationRepos
                    .findByLivrable_Progression_Id(
                        progression.getId())
                    .size()
        );

        // 16. Associer le livrable existant
        // a la progression

        livrable2.setProgression(progression);

        livrableRepos.saveAndFlush(livrable2);

        // Son ancienne observation doit devenir
        // consultable depuis la progression

        assertEquals(
                2,
                observationRepos
                    .findByLivrable_Progression_Id(
                        progression.getId())
                    .size()
        );

        // 17. Validation de la progression

        progression.setStatut(
                StatutProgression.VALIDEE);

        progressionRepos.save(progression);

        // 18. Observation apres validation

        Observation observationApresValidation =
                new Observation("Bon travail, conception validee.",progression,enseignant);

        observationRepos.save(
                observationApresValidation);

        // 19. Synchronisation avec MySQL

        entityManager.flush();

        Long stageId = stage.getId();
        Long etudiantId = etudiant.getId();
        Long enseignantId = enseignant.getId();

        Long progressionId = progression.getId();

        Long livrable1Id = livrable1.getId();
        Long livrable2Id = livrable2.getId();

        Long livrableGeneralId =
                livrableGeneral.getId();

        Long observationLivrable2Id =
                observationLivrable2.getId();

        // Vider le contexte de persistance

        entityManager.clear();

        // 20. Verification des utilisateurs

        assertTrue(
                utilisateurRepos.findByEmail(
                        admin.getEmail()
                ).isPresent()
        );

        // 21. Verification des associations du stage

        assertEquals(
                1,
                stageRepos
                    .findByEtudiantId(etudiantId)
                    .size()
        );

        assertEquals(
                1,
                stageRepos
                    .findByEnseignantId(enseignantId)
                    .size()
        );

        assertEquals(
                1,
                reunionRepos
                    .findByStageId(stageId)
                    .size()
        );

        // 22. Verification de la progression

        Progression progressionBD =
                progressionRepos
                    .findById(progressionId)
                    .orElseThrow();

        assertEquals(
                StatutProgression.VALIDEE,
                progressionBD.getStatut()
        );

        // 23. Verification des livrables

        assertEquals(
                3,
                livrableRepos
                    .findByStageId(stageId)
                    .size()
        );

        assertEquals(
                2,
                livrableRepos
                    .findByProgressionId(progressionId)
                    .size()
        );

        assertEquals(
                1,
                livrableRepos
                    .findByStageIdAndProgressionIsNull(
                        stageId)
                    .size()
        );

        assertNull(
                livrableRepos
                    .findById(livrableGeneralId)
                    .orElseThrow()
                    .getProgression()
        );

        // 24. Verification de toutes les observations

        assertEquals(
                5,
                observationRepos
                    .findByStageId(stageId)
                    .size()
        );

        // 25. Observations generales uniquement

        assertEquals(
                1,
                observationRepos
                    .findByStageIdAndLivrableIsNullAndProgressionIsNull(
                        stageId)
                    .size()
        );

        // 26. Observations directes de la progression

        assertEquals(
                2,
                observationRepos
                    .findByProgressionId(progressionId)
                    .size()
        );

        // 27. Observations indirectes de la progression

        assertEquals(
                2,
                observationRepos
                    .findByLivrable_Progression_Id(
                        progressionId)
                    .size()
        );

        // 28. Observations directes des livrables

        assertEquals(
                1,
                observationRepos
                    .findByLivrableId(livrable1Id)
                    .size()
        );

        assertEquals(
                1,
                observationRepos
                    .findByLivrableId(livrable2Id)
                    .size()
        );

        // 29. Verification de la cible directe

        Observation generale = observationRepos
                .findByStageIdAndLivrableIsNullAndProgressionIsNull(
                    stageId)
                .get(0);

        assertNull(generale.getLivrable());
        assertNull(generale.getProgression());

        Observation surProgression =
                observationRepos
                    .findByProgressionId(progressionId)
                    .get(0);

        assertNull(surProgression.getLivrable());

        assertEquals(
                progressionId,
                surProgression.getProgression().getId()
        );

        Observation surLivrable =
                observationRepos
                    .findByLivrableId(livrable1Id)
                    .get(0);

        assertNull(surLivrable.getProgression());

        assertEquals(
                livrable1Id,
                surLivrable.getLivrable().getId()
        );

        // 30. Verification de la conservation
        // de l'ancienne observation du livrable 2

        Observation ancienneObservation =
                observationRepos
                    .findById(observationLivrable2Id)
                    .orElseThrow();

        assertEquals(
                livrable2Id,
                ancienneObservation.getLivrable().getId()
        );

        assertNull(
                ancienneObservation.getProgression()
        );

        assertEquals(
                progressionId,
                ancienneObservation
                    .getLivrable()
                    .getProgression()
                    .getId()
        );

        // 31. Verification de la coherence des stages

        assertEquals(
                stageId,
                ancienneObservation.getStage().getId()
        );

        assertEquals(
                stageId,
                ancienneObservation
                    .getLivrable()
                    .getProgression()
                    .getStage()
                    .getId()
        );

        // Resultats

        System.out.println(
                "Persistance des utilisateurs : OK");

        System.out.println(
                "Persistance des stages : OK");

        System.out.println(
                "Association Progression-Livrable : OK");

        System.out.println(
                "Association Progression-Observation : OK");

        System.out.println(
                "Association Livrable-Observation : OK");

        System.out.println(
                "Observations directes et indirectes : OK");

        System.out.println(
                "Conservation des anciennes observations : OK");

        System.out.println(
                "Tous les tests de persistance sont valides.");
    }
}