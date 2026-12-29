package com.smartfactory.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO de réponse pour les statistiques des machines.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineStatsResponse {

    /**
     * Nombre total de machines.
     */
    private Long totalMachines;

    /**
     * Répartition des machines par statut.
     * Exemple: {"RUNNING": 15, "STOPPED": 3, "MAINTENANCE": 2}
     */
    private Map<String, Long> machinesByStatus;

    /**
     * Nombre de machines en fonctionnement.
     */
    private Long runningMachines;

    /**
     * Nombre de machines arrêtées.
     */
    private Long stoppedMachines;

    /**
     * Nombre de machines en maintenance.
     */
    private Long maintenanceMachines;

    /**
     * Date de dernière mise à jour.
     */
    private LocalDateTime lastUpdated;
}
