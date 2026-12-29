package com.smartfactory.analytics.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement de télémétrie consommé depuis le topic "telemetry.received".
 * Publié par event-service.
 * 
 * Ce DTO doit être aligné avec le format publié par event-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryEvent {

    /**
     * Identifiant unique de l'événement (permet l'idempotence).
     */
    private Long eventId;

    /**
     * Identifiant de la machine source.
     */
    private Long machineId;

    /**
     * Type de métrique mesurée.
     */
    private String metricType; // TEMPERATURE, VIBRATION, PRESSURE, MACHINE_STATUS

    /**
     * Valeur mesurée par le capteur.
     */
    private Double value;

    /**
     * Horodatage de la mesure.
     */
    private LocalDateTime timestamp;
}
