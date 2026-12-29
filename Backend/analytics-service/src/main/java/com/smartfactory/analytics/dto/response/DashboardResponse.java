package com.smartfactory.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de réponse pour le dashboard global de SmartFactory Monitor.
 * Agrège les statistiques de tous les services.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {

    /**
     * Statistiques des machines.
     */
    private MachineStatsResponse machineStats;

    /**
     * Statistiques des événements.
     */
    private EventStatsResponse eventStats;

    /**
     * Statistiques des alertes.
     */
    private AlertStatsResponse alertStats;

    /**
     * Statistiques des pièces de rechange.
     */
    private SparePartStatsResponse sparePartStats;

    /**
     * Date de génération du dashboard.
     */
    private LocalDateTime generatedAt;
}
