package com.smartfactory.maintenance.client;

/** Corps de POST /api/v1/reservations du Spare Parts Service : une requete par piece. */
public record ReservationRequest(Long pieceId, Long interventionId, int quantite) {
}
