package com.smartfactory.maintenance.messaging;

/**
 * Message publie sur le topic maintenance.completed quand une intervention est terminee.
 * Consommateurs : Machine Service (statut RUNNING), Alert Service (resolution de l'alerte), Analytics Service.
 * Les dates sont en texte ISO-8601 pour rester simples a lire par tous les services.
 */
public record MaintenanceCompletedEvent(
        String eventId,
        Long interventionId,
        Long machineId,
        Long alertId,
        Long technicianId,
        String completedAt) {
}
