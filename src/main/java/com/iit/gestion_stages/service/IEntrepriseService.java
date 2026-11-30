package com.iit.gestion_stages.service;

import java.util.List;

import com.iit.gestion_stages.model.Entreprise;

public interface IEntrepriseService {

    List<Entreprise> findAll();

    Entreprise findById(Long id);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    void delete(Long id);
}