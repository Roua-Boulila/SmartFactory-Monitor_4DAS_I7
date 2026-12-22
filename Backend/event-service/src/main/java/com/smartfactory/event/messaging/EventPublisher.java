package com.smartfactory.event.messaging;

import com.smartfactory.event.model.Event;

/**
 * Publication d'une mesure sur Kafka (topic measure.received).
 * Point d'integration : l'implementation Kafka est ajoutee par l'equipe alert-service.
 * Tant qu'elle n'existe pas, les evenements restent en statut RECEIVED.
 */
public interface EventPublisher {

    /**
     * @return true si le message a bien ete publie
     */
    boolean publish(Event event);
}
