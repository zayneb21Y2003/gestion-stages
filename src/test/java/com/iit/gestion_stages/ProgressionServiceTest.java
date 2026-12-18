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
import com.iit.gestion_stages.service.IProgressionService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class ProgressionServiceTest {

    @Autowired
    private IProgressionService progressionService;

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
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private Etudiant etudiant;
    private Etudiant autreEtudiant;

    private Enseignant enseignant;
    private Enseignant autreEnseignant;

    private Stage stage;

    // Preparation des donnees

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
                LocalDate.of(2027, 2, 1),
                LocalDate.of(2027, 6, 30),
                etudiant,
                entreprise
        );

        stage.setEnseignant(enseignant);
        stage.setStatut(StatutStage.EN_COURS);

        stage = stageRepos.save(stage);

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

    @AfterEach
    void deconnecter() {

        SecurityContextHolder.clearContext();
    }

    // Donnees d'une progression

    private Progression creerDonneesProgression() {

        Progression progression = new Progression();

        progression.setTitre("Conception UML");

        progression.setDescription(
                "Les diagrammes UML sont termines.");

        return progression;
    }

    // Declarer une progression via le service

    private Progression declarerProgression() {

        return progressionService.declarer(
                stage.getId(),
                creerDonneesProgression());
    }

    // TEST 1 : Declaration par l'etudiant

    @Test
    void declarerProgressionEtudiant() {

        Progression resultat = declarerProgression();

        assertNotNull(resultat.getId());

        assertNotNull(resultat.getDateDeclaration());

        assertEquals(
                StatutProgression.EN_ATTENTE,
                resultat.getStatut());

        assertEquals(
                stage.getId(),
                resultat.getStage().getId());

        entityManager.flush();
        entityManager.clear();

        Progression resultatBD = progressionRepos
                .findById(resultat.getId())
                .orElseThrow();

        assertEquals(
                "Conception UML",
                resultatBD.getTitre());
    }

    // TEST 2 : Modification en attente

    @Test
    void modifierProgressionEnAttente() {

        Progression progression =
                declarerProgression();

        Progression modification =
                creerDonneesProgression();

        modification.setTitre(
                "Conception UML modifiee");

        Progression resultat =
                progressionService.modifier(
                    progression.getId(),
                    modification);

        assertEquals(
                "Conception UML modifiee",
                resultat.getTitre());

        assertEquals(
                StatutProgression.EN_ATTENTE,
                resultat.getStatut());
    }

    // TEST 3 : Validation par l'encadrant

    @Test
    void validerProgression() {

        Progression progression =
                declarerProgression();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        progressionService.valider(
                progression.getId());

        entityManager.flush();
        entityManager.clear();

        Progression resultat = progressionRepos
                .findById(progression.getId())
                .orElseThrow();

        assertEquals(
                StatutProgression.VALIDEE,
                resultat.getStatut());
    }

    // TEST 4 : Demande de correction

    @Test
    void demanderCorrection() {

        Progression progression =
                declarerProgression();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        progressionService.demanderCorrection(
                progression.getId());

        entityManager.flush();
        entityManager.clear();

        Progression resultat = progressionRepos
                .findById(progression.getId())
                .orElseThrow();

        assertEquals(
                StatutProgression.A_CORRIGER,
                resultat.getStatut());
    }

    // TEST 5 : Soumission apres correction

    @Test
    void soumettreProgressionCorrigee() {

        Progression progression =
                declarerProgression();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        progressionService.demanderCorrection(
                progression.getId());

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        Progression modification =
                creerDonneesProgression();

        modification.setDescription(
                "Les diagrammes ont ete corriges.");

        Progression resultat =
                progressionService.modifier(
                    progression.getId(),
                    modification);

        assertEquals(
                StatutProgression.EN_ATTENTE,
                resultat.getStatut());

        assertEquals(
                "Les diagrammes ont ete corriges.",
                resultat.getDescription());
    }

    // TEST 6 : Modification apres validation

    @Test
    void refuserModificationProgressionValidee() {

        Progression progression =
                declarerProgression();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        progressionService.valider(
                progression.getId());

        connecter(
                etudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            BusinessException.class,

            () -> progressionService.modifier(
                    progression.getId(),
                    creerDonneesProgression())
        );
    }

    // TEST 7 : Declaration par un autre etudiant

    @Test
    void refuserDeclarationAutreEtudiant() {

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> progressionService.declarer(
                    stage.getId(),
                    creerDonneesProgression())
        );
    }

    // TEST 8 : Validation par un autre enseignant

    @Test
    void refuserValidationAutreEnseignant() {

        Progression progression =
                declarerProgression();

        connecter(
                autreEnseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> progressionService.valider(
                    progression.getId())
        );
    }

    // TEST 9 : Validation par un etudiant

    @Test
    void refuserValidationEtudiant() {

        Progression progression =
                declarerProgression();

        assertThrows(
            ForbiddenOperationException.class,

            () -> progressionService.valider(
                    progression.getId())
        );
    }

    // TEST 10 : Declaration par un enseignant

    @Test
    void refuserDeclarationEnseignant() {

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> progressionService.declarer(
                    stage.getId(),
                    creerDonneesProgression())
        );
    }

    // TEST 11 : Progression sans titre

    @Test
    void refuserProgressionSansTitre() {

        Progression progression =
                creerDonneesProgression();

        progression.setTitre(" ");

        assertThrows(
            BusinessException.class,

            () -> progressionService.declarer(
                    stage.getId(),
                    progression)
        );
    }

    // TEST 12 : Progression sans description

    @Test
    void refuserProgressionSansDescription() {

        Progression progression =
                creerDonneesProgression();

        progression.setDescription(" ");

        assertThrows(
            BusinessException.class,

            () -> progressionService.declarer(
                    stage.getId(),
                    progression)
        );
    }

    // TEST 13 : Consultation par l'etudiant

    @Test
    void consulterProgressionsEtudiant() {

        declarerProgression();

        assertEquals(
            1,
            progressionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 14 : Consultation par l'encadrant

    @Test
    void consulterProgressionsEnseignant() {

        declarerProgression();

        connecter(
                enseignant.getEmail(),
                "ENSEIGNANT");

        assertEquals(
            1,
            progressionService
                .findByStage(stage.getId())
                .size()
        );
    }

    // TEST 15 : Consultation interdite

    @Test
    void refuserConsultationAutreEtudiant() {

        declarerProgression();

        connecter(
                autreEtudiant.getEmail(),
                "ETUDIANT");

        assertThrows(
            ForbiddenOperationException.class,

            () -> progressionService.findByStage(
                    stage.getId())
        );
    }

    // Recharger depuis MySQL pour verifier la persistance effective.
    private Progression relireProgression(Long id) {
        entityManager.flush();
        entityManager.clear();
        return progressionRepos.findById(id).orElseThrow();
    }

    @Test
    void actualiserDateLorsModificationTitre() {
        Long id = declarerProgression().getId();
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();
        assertNull(avant.getDateDerniereModification());

        Progression donnees = creerDonneesProgression();
        donnees.setTitre("Conception UML revisee");
        progressionService.modifier(id, donnees);

        Progression apres = relireProgression(id);
        assertEquals("Conception UML revisee", apres.getTitre());
        assertEquals(declaration, apres.getDateDeclaration());
        assertNotNull(apres.getDateDerniereModification());
        assertEquals(StatutProgression.EN_ATTENTE, apres.getStatut());
    }

    @Test
    void resoumettreApresModificationDescription() {
        Long id = declarerProgression().getId();
        LocalDateTime ancienneDate = LocalDateTime.of(2020, 1, 1, 10, 0);
        Progression avant = relireProgression(id);
        avant.setDateDerniereModification(ancienneDate);
        LocalDateTime declaration = avant.getDateDeclaration();

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.demanderCorrection(id);
        connecter(etudiant.getEmail(), "ETUDIANT");

        Progression donnees = creerDonneesProgression();
        donnees.setDescription("Description revisee apres correction.");
        progressionService.modifier(id, donnees);

        Progression apres = relireProgression(id);
        assertEquals("Description revisee apres correction.", apres.getDescription());
        assertEquals(StatutProgression.EN_ATTENTE, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertNotNull(apres.getDateDerniereModification());
        assertTrue(apres.getDateDerniereModification().isAfter(ancienneDate));

        // L'enseignant peut evaluer une nouvelle fois.
        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.demanderCorrection(id);
        assertEquals(StatutProgression.A_CORRIGER, relireProgression(id).getStatut());
    }

    @Test
    void conserverDateLorsDemandeCorrection() {
        Long id = declarerProgression().getId();
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.demanderCorrection(id);
        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.A_CORRIGER, apres.getStatut());
        assertNull(apres.getDateDerniereModification());
        assertEquals(declaration, apres.getDateDeclaration());

        connecter(etudiant.getEmail(), "ETUDIANT");
        Progression donnees = creerDonneesProgression();
        donnees.setTitre("Titre corrige");
        progressionService.modifier(id, donnees);
        LocalDateTime modification = relireProgression(id).getDateDerniereModification();
        assertNotNull(modification);

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.demanderCorrection(id);
        apres = relireProgression(id);
        assertEquals(StatutProgression.A_CORRIGER, apres.getStatut());
        assertEquals(modification, apres.getDateDerniereModification());
        assertEquals(declaration, apres.getDateDeclaration());
    }

    @Test
    void conserverDateLorsValidation() {
        Long id = declarerProgression().getId();
        Progression donnees = creerDonneesProgression();
        donnees.setTitre("Titre final");
        progressionService.modifier(id, donnees);

        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();
        LocalDateTime modification = avant.getDateDerniereModification();
        assertNotNull(modification);

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.valider(id);

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.VALIDEE, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertEquals(modification, apres.getDateDerniereModification());
    }

    @Test
    void nePasResoumettreSansModificationReelle() {
        Long id = declarerProgression().getId();
        Progression donnees = creerDonneesProgression();
        donnees.setTitre("Titre deja modifie");
        progressionService.modifier(id, donnees);

        connecter(enseignant.getEmail(), "ENSEIGNANT");
        progressionService.demanderCorrection(id);
        Progression avant = relireProgression(id);
        LocalDateTime declaration = avant.getDateDeclaration();
        LocalDateTime modification = avant.getDateDerniereModification();
        assertNotNull(modification);

        connecter(etudiant.getEmail(), "ETUDIANT");
        progressionService.modifier(id, donnees);

        Progression apres = relireProgression(id);
        assertEquals(StatutProgression.A_CORRIGER, apres.getStatut());
        assertEquals(declaration, apres.getDateDeclaration());
        assertEquals(modification, apres.getDateDerniereModification());
    }
}
