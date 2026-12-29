package com.smartfactory.event.messaging;

import com.smartfactory.event.model.EventType;

import java.time.LocalDateTime;

/**
 * Payload publié sur le topic {@code telemetry.received}.
 *
 * <p>Structure alignée avec {@code TelemetryEvent} de l'alert-service
 * et de l'analytics-service :</p>
 * <pre>
 * {
 *   "eventId"    : 101,
 *   "machineId"  : 5,
 *   "metricType" : "TEMPERATURE",
 *   "value"      : 95.5,
 *   "timestamp"  : "2024-06-01T14:30:00"
 * }
 * </pre>
 *
 * <p>Le champ {@code metricType} utilise les valeurs de {@link EventType}
 * qui correspond à {@code MetricType} dans alert-service (TEMPERATURE, VIBRATION,
 * PRESSURE, MACHINE_STATUS).</p>
 */
public record TelemetryEventPayload(
        Long eventId,
        Long machineId,
        EventType metricType,
        Double value,
        LocalDateTime timestamp
) {}
