package com.iit.gestion_stages.service;

import java.util.List;

import com.iit.gestion_stages.model.Enseignant;

public interface IEnseignantService {

    List<Enseignant> findAll();

    Enseignant findById(Long id);

    Enseignant create(Enseignant enseignant);

    Enseignant update(Long id, Enseignant enseignant);

    void delete(Long id);
}