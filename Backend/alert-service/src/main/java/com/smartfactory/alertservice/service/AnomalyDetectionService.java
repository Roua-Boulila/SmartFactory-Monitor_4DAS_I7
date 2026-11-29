package com.smartfactory.alertservice.service;

import com.smartfactory.alertservice.dto.kafka.TelemetryEvent;

/**
 * Contrat du service de détection des anomalies.
 * Reçoit un événement de télémétrie et crée des alertes si des règles sont déclenchées.
 */
public interface AnomalyDetectionService {

    /**
     * Évalue toutes les règles activées compatibles avec le type de métrique
     * de l'événement reçu, et crée une alerte pour chaque règle dont la
     * condition est vérifiée.
     *
     * <p>Cette méthode est idempotente : si une alerte existe déjà pour la
     * combinaison (eventId, alertRule), aucune alerte supplémentaire n'est créée.</p>
     *
     * @param event l'événement de télémétrie reçu depuis Kafka
     */
    void processEvent(TelemetryEvent event);
}
