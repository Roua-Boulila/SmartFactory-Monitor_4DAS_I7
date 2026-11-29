package com.smartfactory.alertservice.dto.kafka;

import com.smartfactory.alertservice.enums.MetricType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement de télémétrie consommé depuis le topic {@code telemetry.received}.
 *
 * <p><strong>Contrat d'interface :</strong> Ce DTO doit être aligné avec le
 * format publié par l'event-service. Les champs ci-dessous représentent la
 * structure attendue. À valider avec l'équipe event-service avant la mise en
 * production.</p>
 *
 * <pre>
 * Exemple JSON publié par l'event-service :
 * {
 *   "eventId"    : 101,
 *   "machineId"  : 5,
 *   "metricType" : "TEMPERATURE",
 *   "value"      : 95.5,
 *   "timestamp"  : "2024-06-01T14:30:00"
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TelemetryEvent {

    /** Identifiant unique de l'événement (permet l'idempotence). */
    private Long eventId;

    /** Identifiant de la machine source. */
    private Long machineId;

    /** Type de métrique mesurée. */
    private MetricType metricType;

    /** Valeur mesurée par le capteur. */
    private Double value;

    /** Horodatage de la mesure. */
    private LocalDateTime timestamp;
}
