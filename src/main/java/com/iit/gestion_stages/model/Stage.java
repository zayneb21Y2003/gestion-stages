package com.iit.gestion_stages.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.iit.gestion_stages.model.enums.StatutSoutenance;
import com.iit.gestion_stages.model.enums.StatutStage;

import jakarta.persistence.*;

@Entity
@Table(name = "stage")
public class Stage {

	@Column(name = "date_soutenance")
	private LocalDateTime dateSoutenance;

	@Enumerated(EnumType.STRING)
	@Column(name = "statut_soutenance", nullable = false)
	private StatutSoutenance statutSoutenance =
	        StatutSoutenance.NON_PLANIFIEE;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sujet;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDate dateDebut;

    
    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutStage statut = StatutStage.PLANIFIE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage")
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage")
    private List<Progression> progressions = new ArrayList<>();

    @OneToMany(mappedBy = "stage")
    private List<Livrable> livrables = new ArrayList<>();

    @OneToMany(mappedBy = "stage")
    private List<Observation> observations = new ArrayList<>();

    public Stage() {
        super();
    }

    public Stage(String sujet, String description,
                 LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Entreprise entreprise) {

        this.sujet = sujet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
        this.statut = StatutStage.PLANIFIE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public List<Reunion> getReunions() {
        return reunions;
    }

    public void setReunions(List<Reunion> reunions) {
        this.reunions = reunions;
    }

    public List<Progression> getProgressions() {
        return progressions;
    }

    public void setProgressions(List<Progression> progressions) {
        this.progressions = progressions;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }
    
    public LocalDateTime getDateSoutenance() {
        return dateSoutenance;
    }

    public void setDateSoutenance(LocalDateTime dateSoutenance) {
        this.dateSoutenance = dateSoutenance;
    }

    public StatutSoutenance getStatutSoutenance() {
        return statutSoutenance;
    }

    public void setStatutSoutenance(
            StatutSoutenance statutSoutenance) {
        this.statutSoutenance = statutSoutenance;
    }
}