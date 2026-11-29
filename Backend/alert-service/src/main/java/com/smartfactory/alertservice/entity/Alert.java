package com.smartfactory.alertservice.entity;

import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Alerte générée lorsqu'une mesure dépasse le seuil d'une règle.
 *
 * <p>{@code eventId} et {@code machineId} sont des identifiants externes
 * provenant respectivement de l'event-service et du machine-service.
 * Aucune relation JPA locale n'est créée pour ces deux champs.</p>
 */
@Entity
@Table(name = "alerts", indexes = {
        @Index(name = "idx_alert_machine_id",  columnList = "machine_id"),
        @Index(name = "idx_alert_status",       columnList = "status"),
        @Index(name = "idx_alert_severity",     columnList = "severity"),
        @Index(name = "idx_alert_event_id",     columnList = "event_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant de l'événement de télémétrie (event-service). */
    @Column(name = "event_id")
    private Long eventId;

    /** Identifiant de la machine concernée (machine-service). */
    @Column(name = "machine_id", nullable = false)
    private Long machineId;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Column(name = "measured_value", nullable = false)
    private Double measuredValue;

    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    /**
     * Règle qui a déclenché cette alerte.
     * Clé étrangère {@code alert_rule_id}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_rule_id", nullable = false)
    private AlertRule alertRule;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = AlertStatus.ACTIVE;
        }
    }
}
