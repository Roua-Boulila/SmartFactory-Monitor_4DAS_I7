package com.smartfactory.alertservice.dto.response;

import com.smartfactory.alertservice.enums.ComparisonOperator;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Représentation d'une règle d'alerte")
public class AlertRuleResponse {

    @Schema(description = "Identifiant unique", example = "1")
    private Long id;

    @Schema(description = "Nom de la règle", example = "Température critique moteur")
    private String name;

    @Schema(description = "Type de métrique surveillée", example = "TEMPERATURE")
    private MetricType metricType;

    @Schema(description = "Opérateur de comparaison", example = "GREATER_THAN")
    private ComparisonOperator operator;

    @Schema(description = "Valeur seuil", example = "80.0")
    private Double threshold;

    @Schema(description = "Sévérité", example = "CRITICAL")
    private Severity severity;

    @Schema(description = "Règle active", example = "true")
    private Boolean enabled;
}
