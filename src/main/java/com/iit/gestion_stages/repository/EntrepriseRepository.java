package com.iit.gestion_stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.gestion_stages.model.Entreprise;

public interface EntrepriseRepository
        extends JpaRepository<Entreprise, Long> {
}