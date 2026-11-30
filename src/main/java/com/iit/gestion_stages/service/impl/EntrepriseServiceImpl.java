package com.iit.gestion_stages.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.gestion_stages.exception.*;
import com.iit.gestion_stages.model.Entreprise;
import com.iit.gestion_stages.repository.*;
import com.iit.gestion_stages.security.ControleAcces;
import com.iit.gestion_stages.service.IEntrepriseService;

@Service
@Transactional
public class EntrepriseServiceImpl implements IEntrepriseService {

    private final EntrepriseRepository entrepriseRepos;
    private final StageRepository stageRepos;
    private final ControleAcces acces;

    public EntrepriseServiceImpl(
            EntrepriseRepository entrepriseRepos,
            StageRepository stageRepos,
            ControleAcces acces) {

        this.entrepriseRepos = entrepriseRepos;
        this.stageRepos = stageRepos;
        this.acces = acces;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> findAll() {
        acces.verifierAdmin();
        return entrepriseRepos.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise findById(Long id) {

        acces.verifierAdmin();

        return entrepriseRepos.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Entreprise introuvable : " + id));
    }

    @Override
    public Entreprise create(Entreprise entreprise) {

        acces.verifierAdmin();

        ValidationMetier.obligatoire(
                entreprise.getNom(), "Nom de l'entreprise");
        ValidationMetier.obligatoire(
                entreprise.getAdresse(), "Adresse");
        Entreprise nouvelle = new Entreprise(
                entreprise.getNom(),
                entreprise.getAdresse(),
                entreprise.getEmail(),
                entreprise.getTelephone()
        );

        return entrepriseRepos.save(nouvelle);
    }

    @Override
    public Entreprise update(Long id, Entreprise donnees) {

        Entreprise entreprise = findById(id);

        ValidationMetier.obligatoire(
                donnees.getNom(), "Nom de l'entreprise");

        entreprise.setNom(donnees.getNom());
        entreprise.setAdresse(donnees.getAdresse());
        entreprise.setEmail(donnees.getEmail());
        entreprise.setTelephone(donnees.getTelephone());

        return entrepriseRepos.save(entreprise);
    }

    @Override
    public void delete(Long id) {

        Entreprise entreprise = findById(id);

        if (stageRepos.existsByEntrepriseId(id)) {

            throw new BusinessException(
                    "Cette entreprise accueille des stages.");
        }

        entrepriseRepos.delete(entreprise);
    }
    
    
}