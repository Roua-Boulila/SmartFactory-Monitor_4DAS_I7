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
 * Document MongoDB stockant les statistiques des événements/mesures.
 * 
 * Mis à jour à chaque événement Kafka provenant de event-service (telemetry.received).
 */
@Document(collection = "event_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventStats {

    /**
     * Identifiant unique du document.
     * Pour les stats globales, on utilise "global" comme ID.
     */
    @Id
    private String id;

    /**
     * Nombre total d'événements enregistrés.
     */
    private Long totalEvents;

    /**
     * Répartition des événements par type de métrique.
     * Clé : type (TEMPERATURE, VIBRATION, PRESSURE, MACHINE_STATUS)
     * Valeur : nombre d'événements de ce type
     */
    @Builder.Default
    private Map<String, Long> eventsByType = new HashMap<>();

    /**
     * Répartition des événements par machine.
     * Clé : machineId
     * Valeur : nombre d'événements pour cette machine
     */
    @Builder.Default
    private Map<String, Long> eventsByMachine = new HashMap<>();

    /**
     * Date du dernier événement reçu.
     */
    private LocalDateTime lastEventTimestamp;

    /**
     * Date de dernière mise à jour des statistiques.
     */
    @LastModifiedDate
    private LocalDateTime lastUpdated;

    /**
     * Incrémente les compteurs pour un nouvel événement.
     */
    public void incrementEvent(String metricType, Long machineId, LocalDateTime timestamp) {
        totalEvents++;
        eventsByType.merge(metricType, 1L, Long::sum);
        eventsByMachine.merge(String.valueOf(machineId), 1L, Long::sum);
        
        if (lastEventTimestamp == null || timestamp.isAfter(lastEventTimestamp)) {
            lastEventTimestamp = timestamp;
        }
    }
}
