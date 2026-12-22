package com.smartfactory.maintenance.client;

import java.util.List;

/** Corps de POST /api/reservations du Spare Parts Service (contrat a valider avec le responsable du service). */
public record ReservationRequest(Long interventionId, List<Ligne> pieces) {

    public record Ligne(Long idPiece, int quantite) {
    }
}
