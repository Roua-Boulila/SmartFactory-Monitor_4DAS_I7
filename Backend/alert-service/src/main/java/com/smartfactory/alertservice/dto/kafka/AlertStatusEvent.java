package com.smartfactory.alertservice.dto.kafka;

import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement publié sur le topic {@code alert.events} lors d'un changement
 * de statut d'une alerte (ACKNOWLEDGED ou RESOLVED).
 *
 * <p>Consommateurs : analytics-service.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertStatusEvent {

    private Long alertId;
    private Long machineId;
    private MetricType metricType;
    private Double measuredValue;
    private Severity severity;
    private AlertStatus previousStatus;
    private AlertStatus newStatus;
    private LocalDateTime changedAt;
    private String eventType; // "ACKNOWLEDGED" or "RESOLVED"
}
