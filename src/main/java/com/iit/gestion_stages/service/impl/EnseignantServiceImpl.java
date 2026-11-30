package com.iit.gestion_stages.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.Enseignant;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IEnseignantService;

@Service
@Transactional
public class EnseignantServiceImpl implements IEnseignantService {

    private final EnseignantRepository enseignantRepos;
    private final UtilisateurRepository utilisateurRepos;
    private final StageRepository stageRepos;
    private final ObservationRepository observationRepos;
    private final PasswordEncoder passwordEncoder;
    private final ControleAcces acces;

    public EnseignantServiceImpl(
            EnseignantRepository enseignantRepos,
            UtilisateurRepository utilisateurRepos,
            StageRepository stageRepos,
            ObservationRepository observationRepos,
            PasswordEncoder passwordEncoder,
            ControleAcces acces) {

        this.enseignantRepos = enseignantRepos;
        this.utilisateurRepos = utilisateurRepos;
        this.stageRepos = stageRepos;
        this.observationRepos = observationRepos;
        this.passwordEncoder = passwordEncoder;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> findAll() {
        acces.verifierAdmin();
        return enseignantRepos.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant findById(Long id) {

        acces.verifierAdmin();

        return enseignantRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Enseignant introuvable : " + id));
    }

    @Override
    public Enseignant create(Enseignant enseignant) {

        acces.verifierAdmin();

        verifierDonnees(enseignant);

        ValidationMetier.obligatoire(
                enseignant.getMotDePasse(), "Mot de passe");

        if (utilisateurRepos.existsByEmail(
                enseignant.getEmail())) {

            throw new BusinessException(
                    "Cet email est deja utilise.");
        }

        Enseignant nouveau = new Enseignant(
                enseignant.getNom(),
                enseignant.getPrenom(),
                enseignant.getEmail(),
                passwordEncoder.encode(
                    enseignant.getMotDePasse()),
                enseignant.getSpecialite()
        );

        return enseignantRepos.save(nouveau);
    }

    @Override
    public Enseignant update(Long id, Enseignant donnees) {

        Enseignant enseignant = findById(id);

        verifierDonnees(donnees);

        if (!enseignant.getEmail().equals(donnees.getEmail())
                && utilisateurRepos.existsByEmail(
                    donnees.getEmail())) {

            throw new BusinessException(
                    "Cet email est deja utilise.");
        }

        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(donnees.getEmail());
        enseignant.setSpecialite(donnees.getSpecialite());

        if (!ValidationMetier.estVide(
                donnees.getMotDePasse())) {

            enseignant.setMotDePasse(
                passwordEncoder.encode(
                    donnees.getMotDePasse()));
        }

        return enseignantRepos.save(enseignant);
    }

    @Override
    public void delete(Long id) {

        Enseignant enseignant = findById(id);

        if (stageRepos.existsByEnseignantId(id)
                || observationRepos.existsByEnseignantId(id)) {

            throw new BusinessException(
                "Enseignant associe a des stages "
                + "ou des observations.");
        }

        enseignantRepos.delete(enseignant);
    }

    private void verifierDonnees(Enseignant enseignant) {

        ValidationMetier.obligatoire(
                enseignant.getNom(), "Nom");

        ValidationMetier.obligatoire(
                enseignant.getPrenom(), "Prenom");

        ValidationMetier.obligatoire(
                enseignant.getEmail(), "Email");

        ValidationMetier.obligatoire(
                enseignant.getSpecialite(), "Specialite");

        enseignant.setEmail(enseignant.getEmail()
                .trim().toLowerCase(Locale.ROOT));
    }
}