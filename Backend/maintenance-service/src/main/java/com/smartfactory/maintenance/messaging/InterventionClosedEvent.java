package com.smartfactory.maintenance.messaging;

/**
 * Message publie sur le topic intervention.closed quand une intervention est terminee.
 * Consommateurs : Machine Service (statut RUNNING), Alert Service (resolution de l'alerte), Analytics Service.
 * Les dates sont en texte ISO-8601 pour rester simples a lire par tous les services.
 */
public record InterventionClosedEvent(
        String eventId,
        Long interventionId,
        Long machineId,
        Long alertId,
        Long technicianId,
        String completedAt) {
}
