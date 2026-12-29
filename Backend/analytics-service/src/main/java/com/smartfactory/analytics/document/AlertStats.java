package com.smartfactory.analytics.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Document MongoDB stockant les statistiques des alertes.
 * 
 * Mis à jour à chaque événement Kafka provenant de alert-service :
 * - alert.created : nouvelle alerte détectée
 * - alert.events : alerte acquittée ou résolue
 */
@Document(collection = "alert_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertStats {

    /**
     * Identifiant unique du document.
     * Pour les stats globales, on utilise "global" comme ID.
     */
    @Id
    private String id;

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
     * Clé : severity (LOW, MEDIUM, HIGH, CRITICAL)
     * Valeur : nombre d'alertes de cette sévérité
     */
    @Builder.Default
    private Map<String, Long> alertsBySeverity = new HashMap<>();

    /**
     * Répartition des alertes par type de métrique.
     * Clé : metricType (TEMPERATURE, VIBRATION, PRESSURE)
     * Valeur : nombre d'alertes liées à cette métrique
     */
    @Builder.Default
    private Map<String, Long> alertsByMetricType = new HashMap<>();

    /**
     * Répartition des alertes par machine.
     * Clé : machineId
     * Valeur : nombre d'alertes pour cette machine
     */
    @Builder.Default
    private Map<String, Long> alertsByMachine = new HashMap<>();

    /**
     * Date de dernière alerte créée.
     */
    private LocalDateTime lastAlertTimestamp;

    /**
     * Date de dernière mise à jour des statistiques.
     */
    @LastModifiedDate
    private LocalDateTime lastUpdated;

    /**
     * Incrémente les compteurs pour une nouvelle alerte.
     */
    public void incrementAlert(String severity, String metricType, Long machineId, LocalDateTime timestamp) {
        totalAlerts++;
        activeAlerts++;
        alertsBySeverity.merge(severity, 1L, Long::sum);
        alertsByMetricType.merge(metricType, 1L, Long::sum);
        alertsByMachine.merge(String.valueOf(machineId), 1L, Long::sum);
        
        if (lastAlertTimestamp == null || timestamp.isAfter(lastAlertTimestamp)) {
            lastAlertTimestamp = timestamp;
        }
    }

    /**
     * Met à jour les compteurs lors d'un acquittement d'alerte.
     */
    public void acknowledgeAlert() {
        if (activeAlerts > 0) {
            activeAlerts--;
            acknowledgedAlerts++;
        }
    }

    /**
     * Met à jour les compteurs lors d'une résolution d'alerte.
     */
    public void resolveAlert(String previousStatus) {
        if ("ACTIVE".equals(previousStatus) && activeAlerts > 0) {
            activeAlerts--;
        } else if ("ACKNOWLEDGED".equals(previousStatus) && acknowledgedAlerts > 0) {
            acknowledgedAlerts--;
        }
        resolvedAlerts++;
    }
}
