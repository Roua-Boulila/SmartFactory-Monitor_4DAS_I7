package com.smartfactory.analytics.service;

import com.smartfactory.analytics.document.AlertStats;
import com.smartfactory.analytics.dto.kafka.AlertCreatedEvent;
import com.smartfactory.analytics.dto.kafka.AlertStatusEvent;
import com.smartfactory.analytics.dto.response.AlertStatsResponse;
import com.smartfactory.analytics.repository.AlertStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Service de gestion des statistiques des alertes.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlertStatsService {

    private static final String GLOBAL_STATS_ID = "global";

    private final AlertStatsRepository repository;
    
    // Cache pour éviter de traiter plusieurs fois la même alerte (idempotence)
    private final Set<Long> processedAlertIds = new HashSet<>();

    /**
     * Récupère les statistiques globales des alertes.
     */
    public AlertStatsResponse getGlobalStats() {
        AlertStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        // Calculer les alertes critiques actives
        Long criticalTotal = stats.getAlertsBySeverity().getOrDefault("CRITICAL", 0L);
        
        return AlertStatsResponse.builder()
                .totalAlerts(stats.getTotalAlerts())
                .activeAlerts(stats.getActiveAlerts())
                .acknowledgedAlerts(stats.getAcknowledgedAlerts())
                .resolvedAlerts(stats.getResolvedAlerts())
                .alertsBySeverity(stats.getAlertsBySeverity())
                .alertsByMetricType(stats.getAlertsByMetricType())
                .alertsByMachine(stats.getAlertsByMachine())
                .criticalActiveAlerts(criticalTotal) // Simplifié pour l'instant
                .lastAlertTimestamp(stats.getLastAlertTimestamp())
                .lastUpdated(stats.getLastUpdated())
                .build();
    }

    /**
     * Traite un événement de création d'alerte reçu depuis Kafka.
     */
    @Transactional
    public void processAlertCreated(AlertCreatedEvent event) {
        // Gestion de l'idempotence
        if (processedAlertIds.contains(event.getAlertId())) {
            log.debug("Alert {} already processed, skipping", event.getAlertId());
            return;
        }

        log.info("Processing alert created event: alertId={}, machineId={}, severity={}",
                event.getAlertId(), event.getMachineId(), event.getSeverity());

        AlertStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        stats.incrementAlert(
                event.getSeverity(),
                event.getMetricType(),
                event.getMachineId(),
                event.getCreatedAt()
        );

        repository.save(stats);
        processedAlertIds.add(event.getAlertId());

        log.info("Alert stats updated: totalAlerts={}, activeAlerts={}",
                stats.getTotalAlerts(), stats.getActiveAlerts());
    }

    /**
     * Traite un événement de changement de statut d'alerte reçu depuis Kafka.
     */
    @Transactional
    public void processAlertStatusChange(AlertStatusEvent event) {
        log.info("Processing alert status change: alertId={}, eventType={}, {} -> {}",
                event.getAlertId(), event.getEventType(),
                event.getPreviousStatus(), event.getNewStatus());

        AlertStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        switch (event.getEventType()) {
            case "ACKNOWLEDGED":
                stats.acknowledgeAlert();
                break;

            case "RESOLVED":
                stats.resolveAlert(event.getPreviousStatus());
                break;

            default:
                log.warn("Unknown alert event type: {}", event.getEventType());
                return;
        }

        repository.save(stats);

        log.info("Alert stats updated after status change: active={}, acknowledged={}, resolved={}",
                stats.getActiveAlerts(), stats.getAcknowledgedAlerts(), stats.getResolvedAlerts());
    }

    /**
     * Crée des statistiques initiales vides.
     */
    private AlertStats createInitialStats() {
        return AlertStats.builder()
                .id(GLOBAL_STATS_ID)
                .totalAlerts(0L)
                .activeAlerts(0L)
                .acknowledgedAlerts(0L)
                .resolvedAlerts(0L)
                .alertsBySeverity(new HashMap<>())
                .alertsByMetricType(new HashMap<>())
                .alertsByMachine(new HashMap<>())
                .build();
    }
}
