package com.smartfactory.analytics.service;

import com.smartfactory.analytics.document.EventStats;
import com.smartfactory.analytics.dto.kafka.TelemetryEvent;
import com.smartfactory.analytics.dto.response.EventStatsResponse;
import com.smartfactory.analytics.repository.EventStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Service de gestion des statistiques des événements.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventStatsService {

    private static final String GLOBAL_STATS_ID = "global";

    private final EventStatsRepository repository;
    
    // Cache pour éviter de traiter plusieurs fois le même événement (idempotence)
    private final Set<Long> processedEventIds = new HashSet<>();

    /**
     * Récupère les statistiques globales des événements.
     */
    public EventStatsResponse getGlobalStats() {
        EventStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        return EventStatsResponse.builder()
                .totalEvents(stats.getTotalEvents())
                .eventsByType(stats.getEventsByType())
                .eventsByMachine(stats.getEventsByMachine())
                .lastEventTimestamp(stats.getLastEventTimestamp())
                .lastUpdated(stats.getLastUpdated())
                .build();
    }

    /**
     * Traite un événement de télémétrie reçu depuis Kafka.
     */
    @Transactional
    public void processEvent(TelemetryEvent event) {
        // Gestion de l'idempotence
        if (processedEventIds.contains(event.getEventId())) {
            log.debug("Event {} already processed, skipping", event.getEventId());
            return;
        }

        log.info("Processing telemetry event: eventId={}, machineId={}, metricType={}",
                event.getEventId(), event.getMachineId(), event.getMetricType());

        EventStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        stats.incrementEvent(event.getMetricType(), event.getMachineId(), event.getTimestamp());
        
        repository.save(stats);
        processedEventIds.add(event.getEventId());

        log.info("Event stats updated: totalEvents={}, lastTimestamp={}",
                stats.getTotalEvents(), stats.getLastEventTimestamp());
    }

    /**
     * Crée des statistiques initiales vides.
     */
    private EventStats createInitialStats() {
        return EventStats.builder()
                .id(GLOBAL_STATS_ID)
                .totalEvents(0L)
                .eventsByType(new HashMap<>())
                .eventsByMachine(new HashMap<>())
                .build();
    }
}
