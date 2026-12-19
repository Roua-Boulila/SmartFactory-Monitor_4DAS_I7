
package com.example.spare_parts_service.dto.reservation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ReservationRequest {

    @NotNull(message = "L'identifiant de la pièce est obligatoire")
    @Positive(message = "L'identifiant de la pièce doit être positif")
    private Long pieceId;

    @NotNull(message = "L'identifiant de l'intervention est obligatoire")
    @Positive(message = "L'identifiant de l'intervention doit être positif")
    private Long interventionId;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être supérieure à zéro")
    private Integer quantite;

    public ReservationRequest() {
    }

    public Long getPieceId() {
        return pieceId;
    }

    public void setPieceId(Long pieceId) {
        this.pieceId = pieceId;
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
}
