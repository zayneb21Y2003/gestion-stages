package com.iit.gestion_stages.service;
import java.util.List;

import com.iit.gestion_stages.model.Etudiant;
public interface IEtudiantService {

    List<Etudiant> findAll();

    Etudiant findById(Long id);

    Etudiant create(Etudiant etudiant);

    Etudiant update(Long id, Etudiant etudiant);

    void delete(Long id);
}