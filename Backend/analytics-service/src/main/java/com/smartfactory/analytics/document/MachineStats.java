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
 * Document MongoDB stockant les statistiques globales des machines.
 * 
 * Ce document est mis à jour à chaque événement Kafka provenant de machine-service :
 * - Création de machine
 * - Modification de statut (RUNNING, STOPPED, MAINTENANCE)
 * - Suppression de machine
 */
@Document(collection = "machine_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineStats {

    /**
     * Identifiant unique du document.
     * Pour les stats globales, on utilise toujours "global" comme ID.
     */
    @Id
    private String id;

    /**
     * Nombre total de machines dans le système.
     */
    private Long totalMachines;

    /**
     * Répartition des machines par statut.
     * Clé : statut (RUNNING, STOPPED, MAINTENANCE)
     * Valeur : nombre de machines dans ce statut
     */
    @Builder.Default
    private Map<String, Long> machinesByStatus = new HashMap<>();

    /**
     * Date de dernière mise à jour des statistiques.
     */
    @LastModifiedDate
    private LocalDateTime lastUpdated;

    /**
     * Version du document pour gestion des modifications concurrentes.
     */
    private Long version;

    /**
     * Incrémente le compteur d'un statut donné.
     */
    public void incrementStatus(String status) {
        machinesByStatus.merge(status, 1L, Long::sum);
        totalMachines++;
    }

    /**
     * Décrémente le compteur d'un statut donné.
     */
    public void decrementStatus(String status) {
        Long current = machinesByStatus.getOrDefault(status, 0L);
        if (current > 0) {
            machinesByStatus.put(status, current - 1);
            if (totalMachines > 0) {
                totalMachines--;
            }
        }
    }

    /**
     * Met à jour les statistiques lors d'un changement de statut.
     */
    public void updateStatus(String oldStatus, String newStatus) {
        decrementStatus(oldStatus);
        incrementStatus(newStatus);
        totalMachines--; // Compensate double increment
    }
}
