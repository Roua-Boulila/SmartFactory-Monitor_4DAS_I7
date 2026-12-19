
package com.example.spare_parts_service.entity;

import com.example.spare_parts_service.enums.StatutReservation;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La pièce est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piece_id", nullable = false)
    private Piece piece;

    @NotNull(message = "L'intervention est obligatoire")
    @Column(nullable = false)
    private Long interventionId;

    @NotNull
    @Min(value = 1, message = "La quantité doit être supérieure à zéro")
    @Column(nullable = false)
    private Integer quantite;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @Column(nullable = false)
    private LocalDateTime dateReservation;

    // Verrou optimiste : empêche une double consommation ou annulation simultanée
    @Version
    private long version;

    // Constructeur sans paramètres
    public Reservation() {
    }

    // Constructeur avec paramètres
    public Reservation(Piece piece, Long interventionId, Integer quantite) {
        this.piece = piece;
        this.interventionId = interventionId;
        this.quantite = quantite;
        this.statut = StatutReservation.RESERVEE;
    }

    // Initialisation automatique de la date
    @PrePersist
    public void prePersist() {
        if (statut == null) {
            statut = StatutReservation.RESERVEE;
        }
        if (dateReservation == null) {
            dateReservation = LocalDateTime.now();
        }
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public Long getInterventionId() {
        return interventionId;
    }

    public void setInterventionId(Long interventionId) {
        this.interventionId = interventionId;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }

    public long getVersion() {
        return version;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }
}
