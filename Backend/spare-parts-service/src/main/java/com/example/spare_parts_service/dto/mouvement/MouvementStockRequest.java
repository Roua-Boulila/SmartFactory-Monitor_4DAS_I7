
package com.example.spare_parts_service.dto.mouvement;

import com.example.spare_parts_service.enums.SensAjustement;
import com.example.spare_parts_service.enums.TypeMouvement;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class MouvementStockRequest {

    @NotNull(message = "La pièce est obligatoire")
    @Positive(message = "L'identifiant doit être positif")
    private Long pieceId;

    @NotNull(message = "Le type de mouvement est obligatoire")
    private TypeMouvement type;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être supérieure à zéro")
    private Integer quantite;

    private Long interventionId;

    @Size(max = 255)
    private String motif;

    private SensAjustement sensAjustement;

    public MouvementStockRequest() {
    }

    public Long getPieceId() {
        return pieceId;
    }

    public void setPieceId(Long pieceId) {
        this.pieceId = pieceId;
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
