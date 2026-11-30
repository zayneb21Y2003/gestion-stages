package com.iit.gestion_stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Enseignant;

public interface EnseignantRepository
        extends JpaRepository<Enseignant, Long> {
}