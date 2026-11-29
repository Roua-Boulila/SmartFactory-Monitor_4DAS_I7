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
 * Événement publié sur le topic {@code alert.created} après la création
 * d'une nouvelle alerte.
 *
 * <p>Consommateurs potentiels : analytics-service, notification-service.</p>
 *
 * <pre>
 * Exemple JSON publié :
 * {
 *   "alertId"       : 1,
 *   "eventId"       : 101,
 *   "machineId"     : 5,
 *   "metricType"    : "TEMPERATURE",
 *   "measuredValue" : 95.5,
 *   "thresholdValue": 80.0,
 *   "severity"      : "CRITICAL",
 *   "status"        : "ACTIVE",
 *   "message"       : "...",
 *   "createdAt"     : "2024-06-01T14:30:00",
 *   "alertRuleId"   : 1,
 *   "alertRuleName" : "Température critique moteur"
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertCreatedEvent {

    private Long alertId;
    private Long eventId;
    private Long machineId;
    private MetricType metricType;
    private Double measuredValue;
    private Double thresholdValue;
    private Severity severity;
    private AlertStatus status;
    private String message;
    private LocalDateTime createdAt;
    private Long alertRuleId;
    private String alertRuleName;
}
