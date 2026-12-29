package com.smartfactory.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO de réponse pour les statistiques des alertes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertStatsResponse {

    /**
     * Nombre total d'alertes créées.
     */
    private Long totalAlerts;

    /**
     * Nombre d'alertes actives (statut ACTIVE).
     */
    private Long activeAlerts;

    /**
     * Nombre d'alertes acquittées (statut ACKNOWLEDGED).
     */
    private Long acknowledgedAlerts;

    /**
     * Nombre d'alertes résolues (statut RESOLVED).
     */
    private Long resolvedAlerts;

    /**
     * Répartition des alertes par niveau de sévérité.
     * Exemple: {"CRITICAL": 5, "HIGH": 15, "MEDIUM": 20, "LOW": 10}
     */
    private Map<String, Long> alertsBySeverity;

    /**
     * Répartition des alertes par type de métrique.
     * Exemple: {"TEMPERATURE": 25, "VIBRATION": 15, "PRESSURE": 10}
     */
    private Map<String, Long> alertsByMetricType;

    /**
     * Répartition des alertes par machine (top 10).
     */
    private Map<String, Long> alertsByMachine;

    /**
     * Nombre d'alertes critiques actives.
     */
    private Long criticalActiveAlerts;

    /**
     * Date de dernière alerte créée.
     */
    private LocalDateTime lastAlertTimestamp;

    /**
     * Date de dernière mise à jour.
     */
    private LocalDateTime lastUpdated;
}
