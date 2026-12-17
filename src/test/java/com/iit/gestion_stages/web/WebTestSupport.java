package com.iit.gestion_stages.web;

import java.time.LocalDate;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.model.Enseignant;
import com.iit.gestion_stages.model.Entreprise;
import com.iit.gestion_stages.model.Etudiant;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IEnseignantService;
import com.iit.gestion_stages.service.IEntrepriseService;
import com.iit.gestion_stages.service.IEtudiantService;
import com.iit.gestion_stages.service.ILivrableService;
import com.iit.gestion_stages.service.IObservationService;
import com.iit.gestion_stages.service.IProgressionService;
import com.iit.gestion_stages.service.IReunionService;
import com.iit.gestion_stages.service.IStageService;

/**
 * Base commune des tests @WebMvcTest de la couche SSR :
 * tous les services utilises par les controleurs web sont mockes,
 * aucune base de donnees n'est necessaire.
 */
abstract class WebTestSupport {

    @MockitoBean
    protected IStageService stageService;

    @MockitoBean
    protected IEtudiantService etudiantService;

    @MockitoBean
    protected IEnseignantService enseignantService;

    @MockitoBean
    protected IEntrepriseService entrepriseService;

    @MockitoBean
    protected IReunionService reunionService;

    @MockitoBean
    protected IProgressionService progressionService;

    @MockitoBean
    protected ILivrableService livrableService;

    @MockitoBean
    protected IObservationService observationService;

    @MockitoBean
    protected ControleAcces controleAcces;

    // ------------------------------------------------------------
    // Jeux de donnees
    // ------------------------------------------------------------

    protected static Administrateur admin() {
        Administrateur admin = new Administrateur(
                "Admin", "Systeme", "admin@iit.tn", "x");
        admin.setId(1L);
        return admin;
    }

    protected static Enseignant enseignant() {
        Enseignant enseignant = new Enseignant(
                "Ben Salah", "Sami", "sami@iit.tn", "x", "Genie logiciel");
        enseignant.setId(2L);
        return enseignant;
    }

    protected static Etudiant etudiant() {
        Etudiant etudiant = new Etudiant(
                "Trabelsi", "Amira", "amira@iit.tn", "x",
                "MAT-001", "Informatique", "3eme annee");
        etudiant.setId(3L);
        return etudiant;
    }

    protected static Stage stage() {
        Entreprise entreprise = new Entreprise(
                "SoftTech", "Sfax", "contact@softtech.tn", "74000000");
        entreprise.setId(4L);

        Stage stage = new Stage(
                "Application de gestion des stages",
                "Developpement d'une application Spring Boot",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 6, 30),
                etudiant(),
                entreprise);
        stage.setId(10L);
        stage.setEnseignant(enseignant());
        stage.setStatut(StatutStage.EN_COURS);
        return stage;
    }
}
