package com.smartfactory.analytics.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement publié sur le topic "alert.created" par alert-service
 * après la création d'une nouvelle alerte.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertCreatedEvent {

    private Long alertId;
    private Long eventId;
    private Long machineId;
    private String metricType; // TEMPERATURE, VIBRATION, PRESSURE, MACHINE_STATUS
    private Double measuredValue;
    private Double thresholdValue;
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL
    private String status; // ACTIVE, ACKNOWLEDGED, RESOLVED
    private String message;
    private LocalDateTime createdAt;
    private Long alertRuleId;
    private String alertRuleName;
}
