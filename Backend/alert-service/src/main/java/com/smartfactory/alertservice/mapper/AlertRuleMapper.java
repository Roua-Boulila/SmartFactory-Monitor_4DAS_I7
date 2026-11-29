package com.smartfactory.alertservice.mapper;

import com.smartfactory.alertservice.dto.request.AlertRuleRequest;
import com.smartfactory.alertservice.dto.response.AlertRuleResponse;
import com.smartfactory.alertservice.entity.AlertRule;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour AlertRule.
 * componentModel = "spring" : Spring injecte le mapper comme un bean.
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AlertRuleMapper {

    /** Request → Entité (pour création). */
    @Mapping(target = "id",     ignore = true)
    @Mapping(target = "alerts", ignore = true)
    AlertRule toEntity(AlertRuleRequest request);

    /** Entité → Response. */
    AlertRuleResponse toResponse(AlertRule alertRule);

    /** Liste d'entités → liste de réponses. */
    List<AlertRuleResponse> toResponseList(List<AlertRule> rules);

    /**
     * Mise à jour partielle : copie uniquement les champs non-null de {@code request}
     * dans l'entité existante.
     */
    @Mapping(target = "id",     ignore = true)
    @Mapping(target = "alerts", ignore = true)
    void updateEntityFromRequest(AlertRuleRequest request, @MappingTarget AlertRule alertRule);
}
