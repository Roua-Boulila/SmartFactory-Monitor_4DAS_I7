package com.smartfactory.maintenance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Piece de rechange demandee pour une intervention (idPiece reference le Spare Parts Service). */
@Entity
@Table(name = "pieces_demandees")
public class PieceDemandee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "intervention_id", nullable = false)
    private Intervention intervention;

    @Column(name = "id_piece", nullable = false)
    private Long idPiece;

    @Column(nullable = false)
    private int quantite;

    protected PieceDemandee() {
        // requis par JPA
    }

    PieceDemandee(Intervention intervention, Long idPiece, int quantite) {
        this.intervention = intervention;
        this.idPiece = idPiece;
        this.quantite = quantite;
    }

    void ajouterQuantite(int supplement) {
        this.quantite += supplement;
    }

    public Long getId() {
        return id;
    }

    public Long getIdPiece() {
        return idPiece;
    }

    public int getQuantite() {
        return quantite;
    }
}
