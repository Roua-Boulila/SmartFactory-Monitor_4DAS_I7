package com.smartfactory.analytics.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement publié sur le topic "alert.events" par alert-service
 * lors d'un changement de statut d'alerte (acquittée ou résolue).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertStatusEvent {

    /**
     * Type d'événement.
     */
    private String eventType; // ACKNOWLEDGED, RESOLVED

    /**
     * Identifiant de l'alerte concernée.
     */
    private Long alertId;

    /**
     * Identifiant de la machine.
     */
    private Long machineId;

    /**
     * Statut précédent de l'alerte.
     */
    private String previousStatus; // ACTIVE, ACKNOWLEDGED

    /**
     * Nouveau statut de l'alerte.
     */
    private String newStatus; // ACKNOWLEDGED, RESOLVED

    /**
     * Horodatage de l'événement.
     */
    private LocalDateTime timestamp;
}
