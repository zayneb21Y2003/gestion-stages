package com.iit.gestion_stages.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    public Administrateur() {
        super();
    }

    public Administrateur(String nom, String prenom,
                          String email, String motDePasse) {
        super(nom, prenom, email, motDePasse);
    }
}