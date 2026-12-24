package com.smartfactory.maintenance.dto;

import com.smartfactory.maintenance.domain.PrioriteIntervention;
import com.smartfactory.maintenance.domain.StatutIntervention;
import com.smartfactory.maintenance.domain.TypeIntervention;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Statistiques sur les interventions (toutes, ou celles d'une machine)")
public record StatistiquesResponse(
        long total,
        Map<StatutIntervention, Long> parStatut,
        Map<TypeIntervention, Long> parType,
        Map<PrioriteIntervention, Long> parPriorite,
        @Schema(description = "Duree moyenne des interventions terminees, en minutes (null si aucune)")
        Double dureeMoyenneMinutes) {
}
