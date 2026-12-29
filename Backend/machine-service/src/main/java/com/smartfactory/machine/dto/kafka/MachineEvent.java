package com.smartfactory.machine.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement Kafka publié sur le topic "machine.events" par machine-service.
 * 
 * Types d'événements :
 * - CREATED : nouvelle machine créée
 * - UPDATED : machine modifiée
 * - DELETED : machine supprimée
 * - STATUS_CHANGED : changement de statut uniquement
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineEvent {

    /**
     * Type d'événement.
     */
    private String eventType; // CREATED, UPDATED, DELETED, STATUS_CHANGED

    /**
     * Identifiant de la machine concernée.
     */
    private Long machineId;

    /**
     * Nom de la machine.
     */
    private String machineName;

    /**
     * Référence de la machine.
     */
    private String machineReference;

    /**
     * Statut actuel de la machine.
     */
    private String status; // RUNNING, STOPPED, MAINTENANCE

    /**
     * Statut précédent (uniquement pour STATUS_CHANGED ou UPDATED).
     */
    private String previousStatus;

    /**
     * Horodatage de l'événement.
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
