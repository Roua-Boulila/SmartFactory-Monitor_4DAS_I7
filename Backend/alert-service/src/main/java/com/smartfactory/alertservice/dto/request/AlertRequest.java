package com.smartfactory.alertservice.dto.request;

import com.smartfactory.alertservice.enums.AlertStatus;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Données pour créer ou modifier une alerte manuellement")
public class AlertRequest {

    @Schema(description = "Identifiant de l'événement externe (event-service)", example = "101")
    private Long eventId;

    @NotNull(message = "L'identifiant de la machine est obligatoire")
    @Schema(description = "Identifiant de la machine (machine-service)", example = "5")
    private Long machineId;

    @NotNull(message = "Le type de métrique est obligatoire")
    @Schema(description = "Type de métrique", example = "TEMPERATURE")
    private MetricType metricType;

    @NotNull(message = "La valeur mesurée est obligatoire")
    @Schema(description = "Valeur mesurée par le capteur", example = "95.5")
    private Double measuredValue;

    @NotNull(message = "La valeur seuil est obligatoire")
    @Schema(description = "Valeur seuil de la règle", example = "80.0")
    private Double thresholdValue;

    @NotNull(message = "La sévérité est obligatoire")
    @Schema(description = "Sévérité de l'alerte", example = "CRITICAL")
    private Severity severity;

    @Schema(description = "Message descriptif", example = "Température moteur M5 : 95.5°C dépasse le seuil de 80°C")
    private String message;

    @Schema(description = "Statut initial", example = "ACTIVE", defaultValue = "ACTIVE")
    private AlertStatus status = AlertStatus.ACTIVE;

    @NotNull(message = "L'identifiant de la règle est obligatoire")
    @Schema(description = "Identifiant de la règle déclenchante", example = "1")
    private Long alertRuleId;
}
