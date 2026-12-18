package com.iit.gestion_stages.web.view;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.iit.gestion_stages.model.Stage;
import com.iit.gestion_stages.model.Entreprise;
import com.iit.gestion_stages.model.enums.StatutStage;
import com.iit.gestion_stages.model.enums.StatutSoutenance;

public class StageEtudiantVue {

    private final Long id;

    private final String sujet;

    private final String description;

    private final LocalDate dateDebut;

    private final LocalDate dateFin;

    private final StatutStage statut;

    private final Entreprise entreprise;

    private final EncadrantVue enseignant;

    private final LocalDateTime dateSoutenance;

    private final StatutSoutenance statutSoutenance;

    public StageEtudiantVue(Stage stage) {

        this.id = stage.getId();
        this.sujet = stage.getSujet();
        this.description = stage.getDescription();
        this.dateDebut = stage.getDateDebut();
        this.dateFin = stage.getDateFin();
        this.statut = stage.getStatut();
        this.entreprise = stage.getEntreprise();

        this.dateSoutenance = stage.getDateSoutenance();
        this.statutSoutenance = stage.getStatutSoutenance();

        // Determiner si l'encadrant a accepte
        boolean encadrementAccepte =

                statut == StatutStage.EN_COURS
                || statut == StatutStage.TERMINE
                || statut == StatutStage.INTERROMPU;

        if (encadrementAccepte
                && stage.getEnseignant() != null) {

            this.enseignant = new EncadrantVue(
                    stage.getEnseignant().getNom(),
                    stage.getEnseignant().getPrenom(),
                    stage.getEnseignant().getSpecialite());

        } else {

            this.enseignant = null;
        }
    }

    public Long getId() {
        return id;
    }

    public String getSujet() {
        return sujet;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public EncadrantVue getEnseignant() {
        return enseignant;
    }

    public LocalDateTime getDateSoutenance() {
        return dateSoutenance;
    }

    public StatutSoutenance getStatutSoutenance() {
        return statutSoutenance;
    }

    // Informations publiques de l'encadrant

    public static class EncadrantVue {

        private final String nom;

        private final String prenom;

        private final String specialite;

        public EncadrantVue(
                String nom,
                String prenom,
                String specialite) {

            this.nom = nom;
            this.prenom = prenom;
            this.specialite = specialite;
        }

        public String getNom() {
            return nom;
        }

        public String getPrenom() {
            return prenom;
        }

        public String getSpecialite() {
            return specialite;
        }
    }
}