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
import com.iit.gestion_stages.service.IReunionService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class ReunionServiceTest {

    @Autowired
    private IReunionService reunionService;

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
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Administrateur admin;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;

    private Enseignant enseignant;
    private Enseignant autreEnseignant;

    private Stage stage;

    // Preparation des donnees avant chaque test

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

        Entreprise entreprise = entrepriseRepos.save(
            new Entreprise(
                "Entreprise Test",
                "Sfax",
                "contact@example.com",
                "74123456"
            )
        );

        stage = new Stage(
                "Application de gestion des stages",
                "Developpement Spring Boot",
                LocalDate.now().minusDays(1),
                LocalDate.now().plusMonths(5),
                etudiant,
                entreprise
        );

        stage.setEnseignant(enseignant);

        stage.setStatut(StatutStage.EN_COURS);

        stage = stageRepos.save(stage);

        entityManager.flush();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");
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

    // Preparation des donnees d'une reunion

    private Reunion creerDonneesReunion() {

        Reunion reunion = new Reunion();

        reunion.setObjet(
                "Suivi de la conception UML");

        reunion.setDateHeure(
                LocalDateTime.now()
                    .plusDays(7)
                    .withNano(0));

        return reunion;
    }

    // Creation d'une reunion via le service

    private Reunion creerReunion() {

        return reunionService.create(
                stage.getId(),
                creerDonneesReunion());
    }

    // TEST 1 : Creation par l'encadrant

    @Test
    void creerReunionEnseignant() {

        Reunion resultat = creerReunion();

        assertNotNull(resultat.getId());

        assertNotNull(resultat.getDateHeure());

        assertEquals(
                "Suivi de la conception UML",
                resultat.getObjet());

        assertEquals(
                stage.getId(),
                resultat.getStage().getId());

        entityManager.flush();
        entityManager.clear();

        assertTrue(
            reunionRepos.findById(
                resultat.getId()).isPresent()
        );
    }

    // TEST 2 : Plusieurs reunions pour un stage

    @Test
    void creerPlusieursReunions() {

        creerReunion();

        Reunion deuxieme = creerDonneesReunion();

        deuxieme.setObjet(
                "Suivi du developpement");

        deuxieme.setDateHeure(
                LocalDateTime.now().plusDays(14));

        reunionService.create(
                stage.getId(),
                deuxieme);

        assertEquals(
            2,
            reunionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 3 : Modification de la reunion

    @Test
    void modifierReunion() {

        Reunion reunion = creerReunion();

        Reunion modification =
                creerDonneesReunion();

        modification.setObjet(
                "Validation de la conception");

        LocalDateTime nouvelleDate =
                LocalDateTime.now()
                    .plusDays(10)
                    .withNano(0);

        modification.setDateHeure(nouvelleDate);

        Reunion resultat = reunionService.update(
                reunion.getId(),
                modification);

        assertEquals(
                reunion.getId(),
                resultat.getId());

        assertEquals(
                "Validation de la conception",
                resultat.getObjet());

        assertEquals(
                nouvelleDate,
                resultat.getDateHeure());

        assertEquals(
                stage.getId(),
                resultat.getStage().getId());
    }

    // TEST 4 : Ajout d'un compte rendu

    @Test
    void ajouterCompteRendu() {

        Reunion reunion = creerReunion();

        Reunion modification = new Reunion();

        modification.setObjet(
                reunion.getObjet());

        modification.setDateHeure(
                reunion.getDateHeure());

        modification.setCompteRendu(
                "Les diagrammes UML sont valides.");

        reunionService.update(
                reunion.getId(),
                modification);

        entityManager.flush();
        entityManager.clear();

        Reunion resultatBD = reunionRepos
                .findById(reunion.getId())
                .orElseThrow();

        assertEquals(
                "Les diagrammes UML sont valides.",
                resultatBD.getCompteRendu());
    }

    // TEST 5 : Suppression d'une reunion

    @Test
    void supprimerReunion() {

        Reunion reunion = creerReunion();

        Long reunionId = reunion.getId();

        reunionService.delete(reunionId);

        entityManager.flush();
        entityManager.clear();

        assertFalse(
            reunionRepos.existsById(reunionId)
        );

        assertTrue(
            stageRepos.existsById(stage.getId())
        );
    }

    // TEST 6 : Consultation par l'encadrant

    @Test
    void consulterReunionsEnseignant() {

        creerReunion();

        assertEquals(
            1,
            reunionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 7 : Consultation par l'etudiant

    @Test
    void consulterReunionsEtudiant() {

        creerReunion();

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertEquals(
            1,
            reunionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 8 : Consultation par l'administrateur

    @Test
    void consulterReunionsAdministrateur() {

        creerReunion();

        connecter(
                admin.getEmail(),
                "ADMIN");

        assertEquals(
            1,
            reunionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 9 : Creation interdite pour l'etudiant

    @Test
    void refuserCreationEtudiant() {

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> reunionService.create(
                    stage.getId(),
                    creerDonneesReunion())
        );
    }

    // TEST 10 : Creation par un autre enseignant

    @Test
    void refuserCreationAutreEnseignant() {

        connecter(
                autreEnseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> reunionService.create(
                    stage.getId(),
                    creerDonneesReunion())
        );
    }

    // TEST 11 : Modification par l'etudiant

    @Test
    void refuserModificationEtudiant() {

        Reunion reunion = creerReunion();

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> reunionService.update(
                    reunion.getId(),
                    creerDonneesReunion())
        );
    }

    // TEST 12 : Suppression par un autre enseignant

    @Test
    void refuserSuppressionAutreEnseignant() {

        Reunion reunion = creerReunion();

        connecter(
                autreEnseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> reunionService.delete(
                    reunion.getId())
        );
    }

    // TEST 13 : Consultation par un autre etudiant

    @Test
    void refuserConsultationAutreEtudiant() {

        creerReunion();

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> reunionService.findByStage(
                    stage.getId())
        );
    }

    // TEST 14 : Reunion sans objet

    @Test
    void refuserReunionSansObjet() {

        Reunion reunion = creerDonneesReunion();

        reunion.setObjet("   ");

        assertThrows(
            BusinessException.class,

            () -> reunionService.create(
                    stage.getId(),
                    reunion)
        );
    }

    // TEST 15 : Reunion sans date

    @Test
    void refuserReunionSansDate() {

        Reunion reunion = creerDonneesReunion();

        reunion.setDateHeure(null);

        assertThrows(
            BusinessException.class,

            () -> reunionService.create(
                    stage.getId(),
                    reunion)
        );
    }

    // TEST 16 : Reunion inexistante

    @Test
    void refuserModificationReunionInexistante() {

        assertThrows(
            ResourceNotFoundException.class,

            () -> reunionService.update(
                    Long.MAX_VALUE,
                    creerDonneesReunion())
        );
    }
}