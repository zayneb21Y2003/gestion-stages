package com.iit.gestion_stages.service.impl;

import java.net.URI;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.*;
import com.iit.gestion_stages.model.enums.*;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.*;
import com.iit.gestion_stages.service.*;

@Service
@Transactional
public class LivrableServiceImpl implements ILivrableService {

    private final LivrableRepository livrableRepos;
    private final ProgressionRepository progressionRepos;
    private final IStageService stageService;
    private final ControleAcces acces;

    public LivrableServiceImpl(
            LivrableRepository livrableRepos,
            ProgressionRepository progressionRepos,
            IStageService stageService,
            ControleAcces acces) {

        this.livrableRepos = livrableRepos;
        this.progressionRepos = progressionRepos;
        this.stageService = stageService;
        this.acces = acces;
    }

    // 1. Consulter tous les livrables du stage

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> findByStage(Long stageId) {

    	Stage stage = stageService.findById(stageId);

    	acces.verifierConsultationSuivi(stage);
        return livrableRepos.findByStageId(stageId);
    }

    // 2. Consulter les livrables d'une progression
    @Override
    public Livrable associerProgression(
            Long livrableId, Long progressionId) {

        // 1. Rechercher le livrable existant
        Livrable livrable = livrableRepos.findById(livrableId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Livrable introuvable : " + livrableId));

        // 2. Verifier les droits de l'etudiant
        acces.verifierEtudiant(livrable.getStage());
        ReglesSuiviStage.verifierStageEnCours(
                livrable.getStage());
        // 3. Rechercher la progression
        Progression progression =
                trouverProgression(progressionId);

        // 4. Verifier que les deux appartiennent au meme stage
        if (!Objects.equals(
                livrable.getStage().getId(),
                progression.getStage().getId())) {

            throw new BusinessException(
                "Le livrable et la progression doivent "
                + "appartenir au meme stage.");
        }

        // 5. Verifier l'ancienne association
        Progression ancienneProgression =
                livrable.getProgression();

        if (ancienneProgression != null) {

            // Le livrable est deja associe a cette progression
            if (Objects.equals(
                    ancienneProgression.getId(),
                    progressionId)) {

                return livrable;
            }

            // Interdire le changement si l'ancienne
            // progression est validee
            if (ancienneProgression.getStatut()
                    == StatutProgression.VALIDEE) {

                throw new BusinessException(
                    "Impossible de retirer un livrable "
                    + "d'une progression validee.");
            }
        }

        // 6. Verifier le statut de la nouvelle progression
        if (progression.getStatut()
                == StatutProgression.VALIDEE) {

            throw new BusinessException(
                "Impossible d'associer un livrable "
                + "a une progression validee.");
        }

        // 7. Associer le livrable a la progression
        livrable.setProgression(progression);
    
        // 8.Resoumettre la progression concernee
        progression.resoumettre();

        progressionRepos.save(progression);

        // 9. Enregistrer la modification
        return livrableRepos.save(livrable);
    }
    @Override
    @Transactional(readOnly = true)
    public List<Livrable> findByProgression(
            Long progressionId) {

        Progression progression =
                trouverProgression(progressionId);

        acces.verifierConsultationSuivi(
                progression.getStage());

        return livrableRepos
                .findByProgressionId(progressionId);
    }

    // 3. Consulter les livrables generaux

    @Override
    @Transactional(readOnly = true)
    public List<Livrable> findGenerauxByStage(
            Long stageId) {

    	Stage stage = stageService.findById(stageId);

    	acces.verifierConsultationSuivi(stage);

        return livrableRepos
                .findByStageIdAndProgressionIsNull(
                        stageId);
    }

    // 4. Deposer un livrable general

    @Override
    public Livrable deposer(
            Long stageId, Livrable donnees) {

        return deposer(stageId, null, donnees);
    }

    // 5. Deposer un livrable

    @Override
    public Livrable deposer(
            Long stageId,
            Long progressionId,
            Livrable donnees) {

        Stage stage = stageService.findById(stageId);

        acces.verifierEtudiant(stage);
        ReglesSuiviStage.verifierStageEnCours(stage);

        verifierDonnees(donnees);

        Livrable livrable;

        // Cas 1 : livrable general

        if (progressionId == null) {

            livrable = new Livrable(
                    donnees.getTitre(),
                    donnees.getDescription(),
                    donnees.getLien(),
                    stage
                    
            );

        } else {

            // Cas 2 : livrable associe a une progression

            Progression progression =
                    trouverProgression(progressionId);

            // Verifier que les stages correspondent

            if (!Objects.equals(
                    stage.getId(),
                    progression.getStage().getId())) {

                throw new BusinessException(
                    "La progression n'appartient pas "
                    + "au meme stage.");
            }

            // Interdire l'ajout apres validation

            if (progression.getStatut()
                    == StatutProgression.VALIDEE) {

                throw new BusinessException(
                    "Impossible d'ajouter un livrable "
                    + "a une progression validee.");
            }

            livrable = new Livrable(
                    donnees.getTitre(),
                    donnees.getDescription(),
                    donnees.getLien(),
                    progression
            );
            
         // Actualiser la progression associee
            progression.resoumettre();

            progressionRepos.save(progression);
        }

        return livrableRepos.save(livrable);
    }

    // 6. Rechercher une progression

    private Progression trouverProgression(Long id) {

        return progressionRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Progression introuvable : " + id));
    }

    // 7. Validation des donnees

    private void verifierDonnees(Livrable livrable) {

        ValidationMetier.obligatoire(
                livrable.getTitre(), "Titre");

        if (ValidationMetier.estVide(livrable.getLien())
                && ValidationMetier.estVide(
                        livrable.getDescription())) {

            throw new BusinessException(
                "Une description ou un lien "
                + "est obligatoire.");
        }

        verifierLien(livrable.getLien());
    }

    // 8. Validation du lien

    private void verifierLien(String lien) {

        if (ValidationMetier.estVide(lien)) {
            return;
        }

        try {

            URI uri = URI.create(lien);

            if (uri.getHost() == null
                    || !("http".equalsIgnoreCase(
                            uri.getScheme())
                    || "https".equalsIgnoreCase(
                            uri.getScheme()))) {

                throw new BusinessException(
                    "Le lien doit etre HTTP ou HTTPS.");
            }

        } catch (IllegalArgumentException e) {

            throw new BusinessException(
                "Le lien du livrable est invalide.");
        }
    }


    
}