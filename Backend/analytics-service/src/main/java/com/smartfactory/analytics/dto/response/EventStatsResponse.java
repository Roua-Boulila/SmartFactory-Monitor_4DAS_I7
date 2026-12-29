package com.smartfactory.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO de réponse pour les statistiques des événements/mesures.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventStatsResponse {

    /**
     * Nombre total d'événements enregistrés.
     */
    private Long totalEvents;

    /**
     * Répartition des événements par type de métrique.
     * Exemple: {"TEMPERATURE": 1500, "VIBRATION": 1200, "PRESSURE": 1000}
     */
    private Map<String, Long> eventsByType;

    /**
     * Répartition des événements par machine (top 10).
     */
    private Map<String, Long> eventsByMachine;

    /**
     * Date du dernier événement reçu.
     */
    private LocalDateTime lastEventTimestamp;

    /**
     * Date de dernière mise à jour.
     */
    private LocalDateTime lastUpdated;
}
