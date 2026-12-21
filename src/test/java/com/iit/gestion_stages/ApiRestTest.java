package com.iit.gestion_stages;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.iit.gestion_stages.model.Administrateur;
import com.iit.gestion_stages.model.Enseignant;
import com.iit.gestion_stages.model.Entreprise;
import com.iit.gestion_stages.model.Etudiant;
import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.repository.EntrepriseRepository;
import com.iit.gestion_stages.repository.StageRepository;
import com.iit.gestion_stages.repository.UtilisateurRepository;

/**
 * Tests d'intégration de l'API REST (partie CSR).
 *
 * Chaque test envoie une vraie requête HTTP simulée (MockMvc) qui traverse
 * Spring Security, le contrôleur REST, le service et la base de données.
 * On vérifie le code HTTP et le JSON renvoyé.
 *
 * @Transactional : tout ce qui est créé est annulé à la fin de chaque test
 * (la base reste propre).
 */
@SpringBootTest
@Transactional
class ApiRestTest {

    @Autowired
    private WebApplicationContext contexte;

    @Autowired
    private UtilisateurRepository utilisateurRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    private MockMvc mvc;

    private Administrateur admin;
    private Etudiant etudiant;
    private Etudiant autreEtudiant;
    private Enseignant enseignant;
    private Stage stagePlanifie;
    private Stage stageEnCours;

    @BeforeEach
    void preparer() {

        // MockMvc avec la chaîne de sécurité réelle de l'application
        mvc = MockMvcBuilders.webAppContextSetup(contexte)
                .apply(springSecurity())
                .build();

        String id = UUID.randomUUID().toString().substring(0, 8);

        admin = utilisateurRepos.save(new Administrateur(
                "Admin", "Test", "admin-" + id + "@test.tn", "x"));

        etudiant = utilisateurRepos.save(new Etudiant(
                "Etudiant", "Un", "etu1-" + id + "@test.tn", "x",
                "M1-" + id, "Informatique", "3eme"));

        autreEtudiant = utilisateurRepos.save(new Etudiant(
                "Etudiant", "Deux", "etu2-" + id + "@test.tn", "x",
                "M2-" + id, "Informatique", "3eme"));

        enseignant = utilisateurRepos.save(new Enseignant(
                "Enseignant", "Test", "ens-" + id + "@test.tn", "x",
                "Reseaux"));

        Entreprise entreprise = entrepriseRepos.save(new Entreprise(
                "Entreprise Test", "Sfax", null, null));

        // Stage PLANIFIE avec un encadrant seulement proposé
        stagePlanifie = new Stage("Stage planifie", "desc",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                etudiant, entreprise);
        stagePlanifie.setEnseignant(enseignant);
        stagePlanifie = stageRepos.save(stagePlanifie);

        // Stage EN_COURS (encadrement accepté)
        stageEnCours = new Stage("Stage en cours", "desc",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                etudiant, entreprise);
        stageEnCours.setEnseignant(enseignant);
        stageEnCours.setStatut(StatutStage.EN_COURS);
        stageEnCours = stageRepos.save(stageEnCours);
    }

    // Utilisateur connecté simulé (même rôle que CustomUserDetailsService)
    private RequestPostProcessor connecte(String email, String role) {
        return SecurityMockMvcRequestPostProcessors.user(email).roles(role);
    }

    // =========================================================
    // 1. Authentification
    // =========================================================

    @Test
    void sansConnexion_lApiRepond401() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jetonCsrf_estPublic() throws Exception {
        mvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void me_renvoieLeRole_sansMotDePasse() throws Exception {
        mvc.perform(get("/api/me").with(connecte(etudiant.getEmail(), "ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.email").value(etudiant.getEmail()))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    // =========================================================
    // 2. Autorisations
    // =========================================================

    @Test
    void etudiant_nePeutPasAppelerLApiAdmin() throws Exception {
        mvc.perform(get("/api/admin/stages").with(connecte(etudiant.getEmail(), "ETUDIANT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiant_nePeutPasVoirLeStageDUnAutre() throws Exception {
        mvc.perform(get("/api/etudiant/stages/" + stageEnCours.getId())
                        .with(connecte(autreEtudiant.getEmail(), "ETUDIANT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void ecritureSansJetonCsrf_estRefusee() throws Exception {
        mvc.perform(post("/api/enseignant/stages/" + stagePlanifie.getId() + "/accepter")
                        .with(connecte(enseignant.getEmail(), "ENSEIGNANT")))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // 3. DTO : données exposées
    // =========================================================

    @Test
    void etudiant_neVoitPasLEncadrantProvisoire() throws Exception {
        mvc.perform(get("/api/etudiant/stages/" + stagePlanifie.getId())
                        .with(connecte(etudiant.getEmail(), "ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage.statut").value("PLANIFIE"))
                .andExpect(jsonPath("$.stage.encadrant").doesNotExist())
                .andExpect(jsonPath("$.suiviAccessible").value(false));
    }

    @Test
    void admin_voitLEncadrantProvisoire() throws Exception {
        mvc.perform(get("/api/admin/stages/" + stagePlanifie.getId())
                        .with(connecte(admin.getEmail(), "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage.encadrant.id").value(enseignant.getId()))
                .andExpect(jsonPath("$.stage.encadrementAccepte").value(false));
    }

    // =========================================================
    // 4. Validation et gestion des erreurs
    // =========================================================

    @Test
    void creationEtudiantInvalide_renvoie400AvecLesChamps() throws Exception {
        mvc.perform(post("/api/admin/etudiants")
                        .with(connecte(admin.getEmail(), "ADMIN")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"\", \"email\": \"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.champs.nom").exists())
                .andExpect(jsonPath("$.champs.email").exists());
    }

    @Test
    void stageInexistant_renvoie404() throws Exception {
        mvc.perform(get("/api/admin/stages/999999999")
                        .with(connecte(admin.getEmail(), "ADMIN")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // =========================================================
    // 5. Règles métier à travers l'API
    // =========================================================

    @Test
    void enseignant_accepteLEncadrement_puisNePeutPasAccepterDeuxFois() throws Exception {
        String url = "/api/enseignant/stages/" + stagePlanifie.getId() + "/accepter";

        mvc.perform(post(url).with(connecte(enseignant.getEmail(), "ENSEIGNANT")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.encadrementAccepte").value(true));

        // Le stage n'est plus PLANIFIE : règle métier -> 409
        mvc.perform(post(url).with(connecte(enseignant.getEmail(), "ENSEIGNANT")).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void etudiant_declareUneProgression() throws Exception {
        mvc.perform(post("/api/etudiant/stages/" + stageEnCours.getId() + "/progressions")
                        .with(connecte(etudiant.getEmail(), "ETUDIANT")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\": \"Etape 1\", \"description\": \"Analyse des besoins\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Etape 1"))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.stageId").value(stageEnCours.getId()));
    }

    @Test
    void terminerSansProgressionValidee_renvoie409() throws Exception {
        mvc.perform(post("/api/enseignant/stages/" + stageEnCours.getId() + "/terminer")
                        .with(connecte(enseignant.getEmail(), "ENSEIGNANT")).with(csrf()))
                .andExpect(status().isConflict());
    }
}
