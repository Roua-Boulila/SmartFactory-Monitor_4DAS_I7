
package com.example.spare_parts_service.entity;

import com.example.spare_parts_service.enums.TypeMouvement;
import com.example.spare_parts_service.enums.SensAjustement;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_stock")
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La pièce est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piece_id", nullable = false)
    private Piece piece;

    @NotNull(message = "Le type de mouvement est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMouvement type;

    @NotNull
    @Min(value = 1, message = "La quantité doit être positive")
    @Column(nullable = false)
    private Integer quantite;

    @Column(nullable = false)
    private LocalDateTime dateMouvement;

    private Long interventionId;

    @Size(max = 255)
    private String motif;

    @Enumerated(EnumType.STRING)
    private SensAjustement sensAjustement;

    // Constructeur sans paramètres
    public MouvementStock() {
    }

    // Constructeur avec paramètres
    public MouvementStock(Piece piece, TypeMouvement type,
                          Integer quantite, Long interventionId,
                          String motif, SensAjustement sensAjustement) {

        this.piece = piece;
        this.type = type;
        this.quantite = quantite;
        this.interventionId = interventionId;
        this.motif = motif;
        this.sensAjustement = sensAjustement;
    }

    // Initialisation automatique de la date
    @PrePersist
    public void prePersist() {
        if (dateMouvement == null) {
            dateMouvement = LocalDateTime.now();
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

    public TypeMouvement getType() {
        return type;
    }

    public void setType(TypeMouvement type) {
        this.type = type;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public LocalDateTime getDateMouvement() {
        return dateMouvement;
    }

    public void setDateMouvement(LocalDateTime dateMouvement) {
        this.dateMouvement = dateMouvement;
    }

    public Long getInterventionId() {
        return interventionId;
    }

    public void setInterventionId(Long interventionId) {
        this.interventionId = interventionId;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public SensAjustement getSensAjustement() {
        return sensAjustement;
    }

    public void setSensAjustement(SensAjustement sensAjustement) {
        this.sensAjustement = sensAjustement;
    }
}
