package com.iit.gestion_stages.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.Etudiant;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IEtudiantService;

@Service
@Transactional
public class EtudiantServiceImpl
        implements IEtudiantService {

    private final EtudiantRepository etudiantRepos;
    private final UtilisateurRepository utilisateurRepos;
    private final StageRepository stageRepos;
    private final PasswordEncoder passwordEncoder;
    private final ControleAcces acces;

    public EtudiantServiceImpl(
            EtudiantRepository etudiantRepos,
            UtilisateurRepository utilisateurRepos,
            StageRepository stageRepos,
            PasswordEncoder passwordEncoder,
            ControleAcces acces) {

        this.etudiantRepos = etudiantRepos;
        this.utilisateurRepos = utilisateurRepos;
        this.stageRepos = stageRepos;
        this.passwordEncoder = passwordEncoder;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> findAll() {
        acces.verifierAdmin();
        return etudiantRepos.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant findById(Long id) {

        acces.verifierAdmin();

        return etudiantRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Etudiant introuvable : " + id));
    }

    @Override
    public Etudiant create(Etudiant etudiant) {

        acces.verifierAdmin();

        verifierDonnees(etudiant);

        ValidationMetier.obligatoire(
                etudiant.getMotDePasse(), "Mot de passe");

        if (utilisateurRepos.existsByEmail(
                etudiant.getEmail())) {

            throw new BusinessException(
                    "Cet email est deja utilise.");
        }

        if (etudiantRepos.existsByMatricule(
                etudiant.getMatricule())) {

            throw new BusinessException(
                    "Ce matricule est deja utilise.");
        }

        Etudiant nouveau = new Etudiant(
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getEmail(),
                passwordEncoder.encode(
                    etudiant.getMotDePasse()),
                etudiant.getMatricule(),
                etudiant.getFiliere(),
                etudiant.getNiveau()
        );

        return etudiantRepos.save(nouveau);
    }

    @Override
    public Etudiant update(Long id, Etudiant donnees) {

        Etudiant etudiant = findById(id);

        verifierDonnees(donnees);

        if (!etudiant.getEmail().equals(donnees.getEmail())
                && utilisateurRepos.existsByEmail(
                    donnees.getEmail())) {

            throw new BusinessException(
                    "Cet email est deja utilise.");
        }

        if (!etudiant.getMatricule().equals(
                donnees.getMatricule())
                && etudiantRepos.existsByMatricule(
                    donnees.getMatricule())) {

            throw new BusinessException(
                    "Ce matricule est deja utilise.");
        }

        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        etudiant.setMatricule(donnees.getMatricule());
        etudiant.setFiliere(donnees.getFiliere());
        etudiant.setNiveau(donnees.getNiveau());

        if (!ValidationMetier.estVide(
                donnees.getMotDePasse())) {

            etudiant.setMotDePasse(
                passwordEncoder.encode(
                    donnees.getMotDePasse()));
        }

        return etudiantRepos.save(etudiant);
    }

    @Override
    public void delete(Long id) {

        Etudiant etudiant = findById(id);

        if (stageRepos.existsByEtudiantId(id)) {

            throw new BusinessException(
                "Impossible de supprimer un etudiant "
                + "associe a un stage.");
        }

        etudiantRepos.delete(etudiant);
    }

    private void verifierDonnees(Etudiant etudiant) {

        ValidationMetier.obligatoire(
                etudiant.getNom(), "Nom");

        ValidationMetier.obligatoire(
                etudiant.getPrenom(), "Prenom");

        ValidationMetier.obligatoire(
                etudiant.getEmail(), "Email");

        ValidationMetier.obligatoire(
                etudiant.getMatricule(), "Matricule");

        ValidationMetier.obligatoire(
                etudiant.getFiliere(), "Filiere");

        ValidationMetier.obligatoire(
                etudiant.getNiveau(), "Niveau");

        etudiant.setEmail(etudiant.getEmail()
                .trim().toLowerCase(Locale.ROOT));
    }
}