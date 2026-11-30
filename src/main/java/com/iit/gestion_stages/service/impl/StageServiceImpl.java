package com.iit.gestion_stages.service.impl;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IStageService;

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

        if (!stage.getReunions().isEmpty()
                || !stage.getProgressions().isEmpty()
                || !stage.getLivrables().isEmpty()
                || !stage.getObservations().isEmpty()) {

            throw new BusinessException(
                "Ce stage contient des elements de suivi. "
                + "Utilisez plutot le statut ANNULE "
                + "si la transition est autorisee.");
        }

        stageRepos.delete(stage);
    }

    @Override
    public Stage affecterEncadrant(
            Long stageId, Long enseignantId) {

        acces.verifierAdmin();

        Stage stage = findById(stageId);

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

        Stage stage = findById(id);

        if (nouveauStatut == null) {
            throw new BusinessException(
                    "Le statut est obligatoire.");
        }

        StatutStage ancien = stage.getStatut();

        if (ancien == nouveauStatut) {
            return stage;
        }

        boolean autorise = switch (ancien) {

            case PLANIFIE ->
                nouveauStatut == StatutStage.EN_COURS
                || nouveauStatut == StatutStage.ANNULE;

            case EN_COURS ->
                nouveauStatut == StatutStage.TERMINE
                || nouveauStatut == StatutStage.ANNULE;

            case TERMINE, ANNULE -> false;
        };

        if (!autorise) {

            throw new BusinessException(
                "Transition de statut non autorisee : "
                + ancien + " vers " + nouveauStatut);
        }

        stage.setStatut(nouveauStatut);

        return stageRepos.save(stage);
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
}