
package com.example.spare_parts_service.dto.mouvement;

import com.example.spare_parts_service.enums.SensAjustement;
import com.example.spare_parts_service.enums.TypeMouvement;

import java.time.LocalDateTime;

public class MouvementStockResponse {

    private Long id;
    private Long pieceId;
    private String pieceReference;
    private TypeMouvement type;
    private Integer quantite;
    private LocalDateTime dateMouvement;
    private Long interventionId;
    private String motif;
    private SensAjustement sensAjustement;

    public MouvementStockResponse() {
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
