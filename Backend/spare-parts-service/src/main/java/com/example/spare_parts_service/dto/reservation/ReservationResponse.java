
package com.example.spare_parts_service.dto.reservation;

import com.example.spare_parts_service.enums.StatutReservation;

import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private Long pieceId;
    private String pieceReference;
    private String pieceNom;
    private Long interventionId;
    private Integer quantite;
    private StatutReservation statut;
    private LocalDateTime dateReservation;

    public ReservationResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPieceId() {
        return pieceId;
    }

    public void setPieceId(Long pieceId) {
        this.pieceId = pieceId;
    }

    public String getPieceReference() {
        return pieceReference;
    }

    public void setPieceReference(String pieceReference) {
        this.pieceReference = pieceReference;
    }

    public String getPieceNom() {
        return pieceNom;
    }

    public void setPieceNom(String pieceNom) {
        this.pieceNom = pieceNom;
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

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }
}
