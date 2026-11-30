package com.iit.gestion_stages.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {

    private String specialite;

    @OneToMany(mappedBy = "enseignant")
    private List<Stage> stages = new ArrayList<>();

    @OneToMany(mappedBy = "enseignant")
    private List<Observation> observations = new ArrayList<>();

    public Enseignant() {
        super();
    }

    public Enseignant(String nom, String prenom,
                      String email, String motDePasse,
                      String specialite) {

        super(nom, prenom, email, motDePasse);
        this.specialite = specialite;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }
}