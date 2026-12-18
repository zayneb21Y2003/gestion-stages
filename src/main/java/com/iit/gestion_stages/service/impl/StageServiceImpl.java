package com.iit.gestion_stages.service.impl;

import java.time.LocalDate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.iit.gestion_stages.service.impl.*;
import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IStageService;
import java.time.LocalDateTime;

import com.iit.gestion_stages.model.enums.StatutProgression;
import com.iit.gestion_stages.model.enums.StatutSoutenance;
import com.iit.gestion_stages.exception.BusinessException;
@Service
@Transactional
public class StageServiceImpl implements IStageService {

    private final StageRepository stageRepos;
    private final EtudiantRepository etudiantRepos;
    private final EnseignantRepository enseignantRepos;
    private final EntrepriseRepository entrepriseRepos;
    private final ControleAcces acces;

    public StageServiceImpl(
            StageRepository stageRepos,
            EtudiantRepository etudiantRepos,
            EnseignantRepository enseignantRepos,
            EntrepriseRepository entrepriseRepos,
            ControleAcces acces) {

        this.stageRepos = stageRepos;
        this.etudiantRepos = etudiantRepos;
        this.enseignantRepos = enseignantRepos;
        this.entrepriseRepos = entrepriseRepos;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> findAll() {
        acces.verifierAdmin();
        return stageRepos.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Stage findById(Long id) {

        Stage stage = stageRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Stage introuvable : " + id));

        acces.verifierConsultationStage(stage);

        return stage;
    }

    @Override
    public Stage create(Stage donnees,
                        Long etudiantId,
                        Long entrepriseId) {

        acces.verifierAdmin();

        verifierDonnees(donnees);

        Etudiant etudiant = etudiantRepos
                .findById(etudiantId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Etudiant introuvable."));

        Entreprise entreprise = entrepriseRepos
                .findById(entrepriseId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Entreprise introuvable."));

        Stage stage = new Stage(
                donnees.getSujet(),
                donnees.getDescription(),
                donnees.getDateDebut(),
                donnees.getDateFin(),
                etudiant,
                entreprise
        );

        stage.setStatut(StatutStage.PLANIFIE);

        return stageRepos.save(stage);
    }

    @Override
    public Stage update(Long id, Stage donnees,
                        Long entrepriseId) {

        acces.verifierAdmin();

        Stage stage = findById(id);
        if (stage.getStatut() == StatutStage.TERMINE
                || stage.getStatut() == StatutStage.INTERROMPU
                || stage.getStatut() == StatutStage.ANNULE) {

            throw new BusinessException(
                    "Ce stage ne peut plus etre modifie.");
        }
        verifierDonnees(donnees);

        Entreprise entreprise = entrepriseRepos
                .findById(entrepriseId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Entreprise introuvable."));

        stage.setSujet(donnees.getSujet());
        stage.setDescription(donnees.getDescription());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.setEntreprise(entreprise);

        return stageRepos.save(stage);
    }

    @Override
    public void delete(Long id) {

        acces.verifierAdmin();

        Stage stage = findById(id);

        // Seuls les stages planifiés ou annulés
        // peuvent être supprimés
        if (stage.getStatut() != StatutStage.PLANIFIE
                && stage.getStatut() != StatutStage.ANNULE) {

            throw new BusinessException(
                    "Ce stage ne peut pas etre supprime.");
        }

        // Vérifier les éléments de suivi
        if (!stage.getReunions().isEmpty()
                || !stage.getProgressions().isEmpty()
                || !stage.getLivrables().isEmpty()
                || !stage.getObservations().isEmpty()) {

            throw new BusinessException(
                    "Ce stage contient des elements de suivi.");
        }

        // Ne pas supprimer un stage ayant un historique
        // de soutenance
        if (stage.getDateSoutenance() != null
                || stage.getStatutSoutenance()
                   != StatutSoutenance.NON_PLANIFIEE) {

            throw new BusinessException(
                    "Ce stage possede une soutenance.");
        }

        stageRepos.delete(stage);
    }

    @Override
    public Stage affecterEncadrant(
            Long stageId, Long enseignantId) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

        if (stage.getStatut() != StatutStage.PLANIFIE) {

            throw new BusinessException(
                    "Seul un stage planifie peut recevoir "
                    + "un encadrant.");
        }

        if (stage.getEnseignant() != null) {

            throw new BusinessException(
                    "Un enseignant est deja affecte. "
                    + "En attente de sa decision.");
        }

        Enseignant enseignant = enseignantRepos
                .findById(enseignantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enseignant introuvable."));

        stage.setEnseignant(enseignant);

        return stageRepos.save(stage);
    }

    @Override
    public Stage changerStatut(
            Long id, StatutStage nouveauStatut) {

        acces.verifierAdmin();

        if (nouveauStatut == null) {
            throw new BusinessException(
                    "Le statut est obligatoire.");
        }

        return switch (nouveauStatut) {

            case ANNULE ->
                    annulerStage(id);

            case INTERROMPU ->
                    interrompreStage(id);

            default ->
                    throw new BusinessException(
                            "Cette transition ne peut pas "
                            + "etre effectuee par l'administrateur.");
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> findByEtudiant(Long etudiantId) {

        Utilisateur utilisateur = acces.utilisateurConnecte();

        if (!(utilisateur instanceof Administrateur)
                && (!(utilisateur instanceof Etudiant)
                    || !Objects.equals(
                        utilisateur.getId(), etudiantId))) {

            throw new ForbiddenOperationException(
                    "Acces non autorise.");
        }

        return stageRepos.findByEtudiantId(etudiantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stage> findByEnseignant(Long enseignantId) {

        Utilisateur utilisateur = acces.utilisateurConnecte();

        if (!(utilisateur instanceof Administrateur)
                && (!(utilisateur instanceof Enseignant)
                    || !Objects.equals(
                        utilisateur.getId(), enseignantId))) {

            throw new ForbiddenOperationException(
                    "Acces non autorise.");
        }

        return stageRepos.findByEnseignantId(enseignantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getStatistiques() {

        acces.verifierAdmin();

        Map<String, Long> statistiques =
                new LinkedHashMap<>();

        statistiques.put("TOTAL_STAGES", stageRepos.count());

        statistiques.put("TOTAL_ETUDIANTS",
                         etudiantRepos.count());

        statistiques.put("TOTAL_ENSEIGNANTS",
                         enseignantRepos.count());

        statistiques.put("TOTAL_ENTREPRISES",
                         entrepriseRepos.count());

        for (StatutStage statut : StatutStage.values()) {

            statistiques.put(
                statut.name(),
                stageRepos.countByStatut(statut));
        }

        return statistiques;
    }

    private void verifierDonnees(Stage stage) {

        ValidationMetier.obligatoire(
                stage.getSujet(), "Sujet");

        LocalDate debut = stage.getDateDebut();
        LocalDate fin = stage.getDateFin();

        if (debut == null || fin == null) {

            throw new BusinessException(
                    "Les dates du stage sont obligatoires.");
        }

        if (fin.isBefore(debut)) {

            throw new BusinessException(
                "La date de fin doit etre posterieure "
                + "ou egale a la date de debut.");
        }
    }
    
    @Override
    public Stage confirmerSoutenance(Long stageId) {

        // 1. Seul l'administrateur peut confirmer la soutenance
        acces.verifierAdmin();

        Stage stage = findById(stageId);

        // 2. Le stage doit être validé par l'enseignant
        if (stage.getStatut() != StatutStage.TERMINE) {
            throw new BusinessException(
                    "Le stage doit etre termine.");
        }

        // 3. La soutenance doit être planifiée
        if (stage.getStatutSoutenance()
                != StatutSoutenance.PLANIFIEE) {
            throw new BusinessException(
                    "La soutenance doit etre planifiee.");
        }

        // 4. Vérifier la date de soutenance
        if (stage.getDateSoutenance() == null) {
            throw new BusinessException(
                    "Aucune date de soutenance disponible.");
        }

        // 5. Interdire la confirmation avant la date prévue
        if (stage.getDateSoutenance()
                .isAfter(LocalDateTime.now())) {
            throw new BusinessException(
                    "La soutenance ne peut pas etre confirmee "
                    + "avant la date prevue.");
        }

        // 6. Confirmer la réalisation
        stage.setStatutSoutenance(
                StatutSoutenance.REALISEE);

        return stageRepos.save(stage);
    }
    @Override
    public Stage accepterEncadrement(Long stageId) {

        Stage stage = findById(stageId);

        acces.verifierEnseignant(stage);

        if (stage.getStatut() != StatutStage.PLANIFIE) {
            throw new BusinessException(
                    "Seul un stage planifie peut etre accepte.");
        }

        stage.setStatut(StatutStage.EN_COURS);

        return stageRepos.save(stage);
    }
    @Override
    public Stage refuserEncadrement(Long stageId) {

        Stage stage = findById(stageId);

        acces.verifierEnseignant(stage);

        if (stage.getStatut() != StatutStage.PLANIFIE) {
            throw new BusinessException(
                    "Seul un stage planifie peut etre refuse.");
        }

        stage.setEnseignant(null);

        return stageRepos.save(stage);
    }
    
    @Override
    public Stage validerStage(Long stageId) {

        Stage stage = findById(stageId);

        acces.verifierEnseignant(stage);

        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new BusinessException(
                    "Seul un stage en cours peut etre valide.");
        }

        if (stage.getProgressions().isEmpty()) {
            throw new BusinessException(
                    "Le stage doit contenir au moins "
                    + "une progression.");
        }

        for (Progression progression : stage.getProgressions()) {

            if (progression.getStatut()
                    != StatutProgression.VALIDEE) {

                throw new BusinessException(
                        "Toutes les progressions doivent "
                        + "etre validees.");
            }
        }

        stage.setStatut(StatutStage.TERMINE);

        return stageRepos.save(stage);
    }
    
    @Override
    public Stage interrompreStage(Long stageId) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new BusinessException(
                    "Seul un stage en cours peut etre interrompu.");
        }

        stage.setStatut(StatutStage.INTERROMPU);

        return stageRepos.save(stage);
    }
    
    @Override
    public Stage annulerStage(Long stageId) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

        if (stage.getStatut() != StatutStage.PLANIFIE) {
            throw new BusinessException(
                    "Seul un stage planifie peut etre annule.");
        }

        stage.setStatut(StatutStage.ANNULE);

        stage.setEnseignant(null);

        return stageRepos.save(stage);
    }
    
    @Override
    public Stage programmerSoutenance(
            Long stageId, LocalDateTime dateSoutenance) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

        // Le stage doit être validé
        if (stage.getStatut() != StatutStage.TERMINE) {
            throw new BusinessException(
                    "Le stage doit etre termine avant "
                    + "de programmer une soutenance.");
        }

        // Une soutenance réalisée ne peut pas être reprogrammée
        if (stage.getStatutSoutenance()
                == StatutSoutenance.REALISEE) {

            throw new BusinessException(
                    "La soutenance est deja realisee.");
        }

        // La date est obligatoire
        if (dateSoutenance == null) {
            throw new BusinessException(
                    "La date de soutenance est obligatoire.");
        }

        // La date doit être future
        if (!dateSoutenance.isAfter(LocalDateTime.now())) {

            throw new BusinessException(
                    "La date de soutenance doit etre future.");
        }

        stage.setDateSoutenance(dateSoutenance);

        stage.setStatutSoutenance(
                StatutSoutenance.PLANIFIEE);

        return stageRepos.save(stage);
    }
    
    @Override
    public Stage annulerSoutenance(Long stageId) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

        if (stage.getStatut() != StatutStage.TERMINE) {

            throw new BusinessException(
                    "Le stage doit etre termine.");
        }

        if (stage.getStatutSoutenance()
                != StatutSoutenance.PLANIFIEE) {

            throw new BusinessException(
                    "Seule une soutenance planifiee "
                    + "peut etre annulee.");
        }

        stage.setStatutSoutenance(
                StatutSoutenance.ANNULEE);

        return stageRepos.save(stage);
    }
}