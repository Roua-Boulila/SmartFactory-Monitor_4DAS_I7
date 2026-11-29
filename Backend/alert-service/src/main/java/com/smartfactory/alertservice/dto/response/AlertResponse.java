package com.smartfactory.alertservice.dto.response;

import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Représentation complète d'une alerte")
public class AlertResponse {

    @Schema(description = "Identifiant de l'alerte", example = "1")
    private Long id;

    @Schema(description = "Identifiant de l'événement source", example = "101")
    private Long eventId;

    @Schema(description = "Identifiant de la machine", example = "5")
    private Long machineId;

    @Schema(description = "Type de métrique", example = "TEMPERATURE")
    private MetricType metricType;

    @Schema(description = "Valeur mesurée", example = "95.5")
    private Double measuredValue;

    @Schema(description = "Valeur seuil de la règle", example = "80.0")
    private Double thresholdValue;

    @Schema(description = "Sévérité", example = "CRITICAL")
    private Severity severity;

    @Schema(description = "Message de l'alerte")
    private String message;

    @Schema(description = "Statut courant", example = "ACTIVE")
    private AlertStatus status;

    @Schema(description = "Date de création")
    private LocalDateTime createdAt;

    @Schema(description = "Date de résolution (null si non résolue)")
    private LocalDateTime resolvedAt;

    @Schema(description = "Résumé de la règle déclenchante")
    private AlertRuleSummary alertRule;

    /**
     * Résumé de la règle pour éviter la récursion JSON Alert → AlertRule → [alerts] → Alert.
     */
    @Data
    @Schema(description = "Résumé de la règle d'alerte associée")
    public static class AlertRuleSummary {
        private Long id;
        private String name;
    }
}
