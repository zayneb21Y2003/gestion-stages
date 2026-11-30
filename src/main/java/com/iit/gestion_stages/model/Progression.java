package com.iit.gestion_stages.model;

import java.time.LocalDateTime;

import com.iit.gestion_stages.model.enums.StatutProgression;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "progression")
public class Progression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 3000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime dateDeclaration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutProgression statut =
            StatutProgression.EN_ATTENTE;

    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
    
    @OneToMany(mappedBy = "progression")
    private List<Livrable> livrables = new ArrayList<>();
    
    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }
    
    @OneToMany(mappedBy = "progression")
    private List<Observation> observations = new ArrayList<>();
    
    public Progression() {
        super();
    }

    public Progression(String titre, String description,
                       Stage stage) {
        this.titre = titre;
        this.description = description;
        this.stage = stage;
        this.statut = StatutProgression.EN_ATTENTE;
    }

    @PrePersist
    public void prePersist() {
        if (dateDeclaration == null) {
            dateDeclaration = LocalDateTime.now();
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

    public LocalDateTime getDateDeclaration() {
        return dateDeclaration;
    }

    public void setDateDeclaration(LocalDateTime dateDeclaration) {
        this.dateDeclaration = dateDeclaration;
    }

    public StatutProgression getStatut() {
        return statut;
    }

    public void setStatut(StatutProgression statut) {
        this.statut = statut;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}