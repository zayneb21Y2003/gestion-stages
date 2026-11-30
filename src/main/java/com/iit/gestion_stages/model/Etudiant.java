package com.iit.gestion_stages.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Utilisateur {

    @Column(unique = true)
    private String matricule;

    private String filiere;

    private String niveau;

    @OneToMany(mappedBy = "etudiant")
    private List<Stage> stages = new ArrayList<>();

    public Etudiant() {
        super();
    }

    public Etudiant(String nom, String prenom,
                    String email, String motDePasse,
                    String matricule, String filiere,
                    String niveau) {

        super(nom, prenom, email, motDePasse);
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }
}