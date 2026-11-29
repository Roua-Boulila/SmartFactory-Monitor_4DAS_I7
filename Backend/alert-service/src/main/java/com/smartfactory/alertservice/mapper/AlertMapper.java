package com.smartfactory.alertservice.mapper;

import com.smartfactory.alertservice.dto.response.AlertResponse;
import com.smartfactory.alertservice.entity.Alert;
import com.smartfactory.alertservice.entity.AlertRule;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour Alert.
 *
 * <p>La relation bidirectionnelle Alert ↔ AlertRule est cassée au niveau
 * JSON en ne projetant que l'id et le nom de la règle dans {@link AlertResponse.AlertRuleSummary}.
 * Cela évite la récursion infinie lors de la sérialisation.</p>
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AlertMapper {

    /**
     * Entité → Response.
     * Le champ {@code alertRule} de Alert est mappé vers {@code AlertRuleSummary}
     * en ne prenant que l'id et le nom.
     */
    @Mapping(target = "alertRule", source = "alertRule")
    AlertResponse toResponse(Alert alert);

    /** Entité AlertRule → AlertRuleSummary (projection partielle). */
    AlertResponse.AlertRuleSummary toSummary(AlertRule alertRule);

    /** Liste d'entités → liste de réponses. */
    List<AlertResponse> toResponseList(List<Alert> alerts);
}
