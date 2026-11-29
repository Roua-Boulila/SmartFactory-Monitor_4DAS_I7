package com.smartfactory.alertservice.dto.request;

import com.smartfactory.alertservice.enums.ComparisonOperator;
import com.smartfactory.alertservice.enums.MetricType;
import com.smartfactory.alertservice.enums.Severity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Données pour créer ou modifier une règle d'alerte")
public class AlertRuleRequest {

    @NotBlank(message = "Le nom de la règle est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    @Schema(description = "Nom unique de la règle", example = "Température critique moteur")
    private String name;

    @NotNull(message = "Le type de métrique est obligatoire")
    @Schema(description = "Type de métrique surveillée", example = "TEMPERATURE")
    private MetricType metricType;

    @NotNull(message = "L'opérateur de comparaison est obligatoire")
    @Schema(description = "Opérateur de comparaison", example = "GREATER_THAN")
    private ComparisonOperator operator;

    @NotNull(message = "Le seuil est obligatoire")
    @Positive(message = "Le seuil doit être positif")
    @Schema(description = "Valeur seuil déclenchant l'alerte", example = "80.0")
    private Double threshold;

    @NotNull(message = "La sévérité est obligatoire")
    @Schema(description = "Niveau de sévérité associé", example = "CRITICAL")
    private Severity severity;

    @Schema(description = "Règle activée ou désactivée", example = "true", defaultValue = "true")
    private Boolean enabled = true;
}
