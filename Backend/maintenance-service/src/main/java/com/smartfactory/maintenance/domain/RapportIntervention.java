package com.smartfactory.maintenance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Rapport redige par le technicien a la cloture d'une intervention. */
@Entity
@Table(name = "rapports_intervention")
public class RapportIntervention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intervention_id", nullable = false, unique = true)
    private Intervention intervention;

    @Column(nullable = false, length = 1000)
    private String resume;

    @Column(name = "actions_realisees", length = 2000)
    private String actionsRealisees;

    @Column(name = "duree_minutes", nullable = false)
    private int dureeMinutes;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    protected RapportIntervention() {
        // requis par JPA
    }

    public RapportIntervention(String resume, String actionsRealisees, int dureeMinutes) {
        this.resume = resume;
        this.actionsRealisees = actionsRealisees;
        this.dureeMinutes = dureeMinutes;
    }

    @PrePersist
    void avantInsertion() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }

    void setIntervention(Intervention intervention) {
        this.intervention = intervention;
    }

    public Long getId() {
        return id;
    }

    public String getResume() {
        return resume;
    }

    public String getActionsRealisees() {
        return actionsRealisees;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
