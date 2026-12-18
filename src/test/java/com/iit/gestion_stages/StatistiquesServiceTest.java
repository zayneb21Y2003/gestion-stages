package com.iit.gestion_stages;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Map;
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
class StatistiquesServiceTest {

 //les cles/status des stages

	private static final String TOTAL = "TOTAL_STAGES";
	private static final String PLANIFIES = "PLANIFIE";
	private static final String EN_COURS = "EN_COURS";
	private static final String TERMINES = "TERMINE";
	private static final String ANNULES = "ANNULE";
	private static final String INTERROMPUS = "INTERROMPU";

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
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Administrateur admin;

    private Etudiant etudiant;

    private Enseignant enseignant;

    private Entreprise entreprise;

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

        entreprise = entrepriseRepos.save(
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

    // Creation d'un stage avec un statut donne

    private Stage creerStage(StatutStage statut) {

        Stage stage = new Stage(
                "Stage Test " + UUID.randomUUID(),
                "Test des statistiques",
                LocalDate.now(),
                LocalDate.now().plusMonths(5),
                etudiant,
                entreprise
        );

        if (statut != StatutStage.ANNULE) {
            stage.setEnseignant(enseignant);
        }

        stage.setStatut(statut);

        return stageRepos.saveAndFlush(stage);
    }

    // Verification de la presence d'une statistique

    private long valeur(Map<String, Long> statistiques,String cle) {

        assertTrue(
            statistiques.containsKey(cle),
            "Cle statistique absente : " + cle
        );

        assertNotNull(statistiques.get(cle));

        return statistiques.get(cle);
    }

    // TEST 1 : Verification des cles

    @Test
    void verifierStructureStatistiques() {

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertNotNull(statistiques);

        assertTrue(statistiques.containsKey(TOTAL));

        assertTrue(statistiques.containsKey(PLANIFIES));

        assertTrue(statistiques.containsKey(EN_COURS));

        assertTrue(statistiques.containsKey(TERMINES));

        assertTrue(statistiques.containsKey(ANNULES));
        assertTrue(statistiques.containsKey(INTERROMPUS));
    }

    // TEST 2 : Nombre total de stages

    @Test
    void verifierNombreTotalStages() {

        long avant = stageRepos.count();

        creerStage(StatutStage.PLANIFIE);

        creerStage(StatutStage.EN_COURS);

        creerStage(StatutStage.TERMINE);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                avant + 3,
                valeur(statistiques, TOTAL));
    }

    // TEST 3 : Nombre de stages planifies

    @Test
    void verifierStagesPlanifies() {

        long avant = stageRepos.countByStatut(
                StatutStage.PLANIFIE);

        creerStage(StatutStage.PLANIFIE);

        creerStage(StatutStage.PLANIFIE);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                avant + 2,
                valeur(statistiques, PLANIFIES));
    }

    // TEST 4 : Nombre de stages en cours

    @Test
    void verifierStagesEnCours() {

        long avant = stageRepos.countByStatut(
                StatutStage.EN_COURS);

        creerStage(StatutStage.EN_COURS);

        creerStage(StatutStage.EN_COURS);

        creerStage(StatutStage.EN_COURS);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                avant + 3,
                valeur(statistiques, EN_COURS));
    }

    // TEST 5 : Nombre de stages termines

    @Test
    void verifierStagesTermines() {

        long avant = stageRepos.countByStatut(
                StatutStage.TERMINE);

        creerStage(StatutStage.TERMINE);

        creerStage(StatutStage.TERMINE);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                avant + 2,
                valeur(statistiques, TERMINES));
    }

    // TEST 6 : Nombre de stages annules

    @Test
    void verifierStagesAnnules() {

        long avant = stageRepos.countByStatut(
                StatutStage.ANNULE);

        creerStage(StatutStage.ANNULE);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                avant + 1,
                valeur(statistiques, ANNULES));
    }

    // TEST 7 : Coherence des statistiques

    @Test
    void verifierCoherenceStatistiques() {

        creerStage(StatutStage.PLANIFIE);

        creerStage(StatutStage.EN_COURS);

        creerStage(StatutStage.TERMINE);

        creerStage(StatutStage.ANNULE);
        creerStage(StatutStage.INTERROMPU);

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        long total = valeur(statistiques, TOTAL);

        long somme =
                valeur(statistiques, PLANIFIES)
                + valeur(statistiques, EN_COURS)
                + valeur(statistiques, TERMINES)
                + valeur(statistiques, ANNULES)
                + valeur(statistiques, INTERROMPUS);

        assertEquals(total, somme);

        assertEquals(
                stageRepos.count(),
                total);

        assertEquals(
                stageRepos.countByStatut(
                    StatutStage.PLANIFIE),
                valeur(statistiques, PLANIFIES));

        assertEquals(
                stageRepos.countByStatut(
                    StatutStage.EN_COURS),
                valeur(statistiques, EN_COURS));

        assertEquals(
                stageRepos.countByStatut(
                    StatutStage.TERMINE),
                valeur(statistiques, TERMINES));

        assertEquals(
                stageRepos.countByStatut(
                    StatutStage.ANNULE),
                valeur(statistiques, ANNULES));

        assertEquals(stageRepos.countByStatut(StatutStage.INTERROMPU),
                valeur(statistiques, INTERROMPUS));
    }

    // TEST 8 : Actualisation apres changement de statut

    @Test
    void actualiserStatistiquesApresChangementStatut() {

        Stage stage = creerStage(
                StatutStage.PLANIFIE);

        Map<String, Long> avant =
                stageService.getStatistiques();

        long totalAvant = valeur(avant, TOTAL);

        long planifiesAvant =
                valeur(avant, PLANIFIES);

        long enCoursAvant =
                valeur(avant, EN_COURS);

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        stageService.accepterEncadrement(stage.getId());
        connecter(admin.getEmail(), "ADMIN");

        entityManager.flush();

        Map<String, Long> apres =
                stageService.getStatistiques();

        assertEquals(
                totalAvant,
                valeur(apres, TOTAL));

        assertEquals(
                planifiesAvant - 1,
                valeur(apres, PLANIFIES));

        assertEquals(
                enCoursAvant + 1,
                valeur(apres, EN_COURS));
    }

    // TEST 9 : Acces interdit pour un etudiant

    @Test
    void refuserStatistiquesEtudiant() {

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.getStatistiques()
        );
    }

    // TEST 10 : Acces interdit pour un enseignant

    @Test
    void refuserStatistiquesEnseignant() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> stageService.getStatistiques()
        );
    }
    @Test
    void verifierTotalEtudiants() {

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                etudiantRepos.count(),
                valeur(statistiques, "TOTAL_ETUDIANTS"));
    }
    
    @Test
    void verifierTotalEnseignants() {

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                enseignantRepos.count(),
                valeur(statistiques, "TOTAL_ENSEIGNANTS"));
    }
    
    @Test
    void verifierTotalEntreprises() {

        Map<String, Long> statistiques =
                stageService.getStatistiques();

        assertEquals(
                entrepriseRepos.count(),
                valeur(statistiques, "TOTAL_ENTREPRISES"));
    }

    @Test
    void verifierStagesInterrompus() {
        long avant = stageRepos.countByStatut(StatutStage.INTERROMPU);
        creerStage(StatutStage.INTERROMPU);
        creerStage(StatutStage.INTERROMPU);
        assertEquals(avant + 2,
                valeur(stageService.getStatistiques(), INTERROMPUS));
    }

    @Test
    void actualiserStatistiquesApresInterruption() {
        Stage stage = creerStage(StatutStage.EN_COURS);
        Map<String, Long> avant = stageService.getStatistiques();
        stageService.interrompreStage(stage.getId());
        entityManager.flush();
        Map<String, Long> apres = stageService.getStatistiques();
        assertEquals(valeur(avant, TOTAL), valeur(apres, TOTAL));
        assertEquals(valeur(avant, EN_COURS) - 1, valeur(apres, EN_COURS));
        assertEquals(valeur(avant, INTERROMPUS) + 1,
                valeur(apres, INTERROMPUS));
    }
}
