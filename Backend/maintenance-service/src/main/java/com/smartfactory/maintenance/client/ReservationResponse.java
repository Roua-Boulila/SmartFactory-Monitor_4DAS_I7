package com.smartfactory.maintenance.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Reservation du Spare Parts Service ; statut : RESERVEE, CONSOMMEE ou ANNULEE. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ReservationResponse(Long id, Long pieceId, String statut) {

    public boolean active() {
        return "RESERVEE".equals(statut);
    }
}
