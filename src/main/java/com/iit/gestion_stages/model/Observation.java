package com.iit.gestion_stages.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "observation")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 3000)
    private String contenu;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livrable_id")
    private Livrable livrable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "progression_id")
    private Progression progression;
    
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    public Observation() {
        super();
    }

    // Constructeur pour une observation générale
    public Observation(String contenu, Stage stage,
                       Enseignant enseignant) {
        this.contenu = contenu;
        this.stage = stage;
        this.enseignant = enseignant;
    }

    // Constructeur pour une observation sur un livrable
    public Observation(String contenu, Livrable livrable,
                       Enseignant enseignant) {
        this.contenu = contenu;
        this.livrable = livrable;
        this.stage = livrable.getStage();
        this.enseignant = enseignant;
    }
 // Constructeur pour une observation sur une progression
    public Observation(String contenu, Progression progression,
                       Enseignant enseignant) {
        this.contenu = contenu;
        this.progression = progression;
        this.stage = progression.getStage();
        this.enseignant = enseignant;
    }
    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Livrable getLivrable() {
        return livrable;
    }

    public void setLivrable(Livrable livrable) {
        this.livrable = livrable;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }
    
    
    public Progression getProgression() {
        return progression;
    }

    public void setProgression(Progression progression) {
        this.progression = progression;
    }
}