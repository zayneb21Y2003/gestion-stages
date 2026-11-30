package com.iit.gestion_stages.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "livrable")
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(length = 2048)
    private String lien;

    @Column(nullable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "progression_id")
    private Progression progression;
    
    
    @OneToMany(mappedBy = "livrable")
    private List<Observation> observations = new ArrayList<>();

    public Livrable() {
        super();
    }

    public Livrable(String titre, String description,
                    String lien, Stage stage) {
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.stage = stage;
    }
//livrable(s) associée(s) a un progression
    public Livrable(String titre, String description,
            String lien, Progression progression) {

this.titre = titre;
this.description = description;
this.lien = lien;
this.progression = progression;
//garantir, lors de la construction du livrable, qu'il appartient au même stage que sa progression
this.stage = progression.getStage();
}
    @PrePersist
    public void prePersist() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }
    
    public Progression getProgression() {
        return progression;
    }

    public void setProgression(Progression progression) {
        this.progression = progression;
    }
}