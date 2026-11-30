package com.iit.gestion_stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Etudiant;

public interface EtudiantRepository
        extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    boolean existsByMatricule(String matricule);
}