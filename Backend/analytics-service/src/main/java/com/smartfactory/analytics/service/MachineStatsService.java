package com.smartfactory.analytics.service;

import com.smartfactory.analytics.document.MachineStats;
import com.smartfactory.analytics.dto.kafka.MachineEvent;
import com.smartfactory.analytics.dto.response.MachineStatsResponse;
import com.smartfactory.analytics.repository.MachineStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;

/**
 * Service de gestion des statistiques des machines.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MachineStatsService {

    private static final String GLOBAL_STATS_ID = "global";

    private final MachineStatsRepository repository;

    /**
     * Récupère les statistiques globales des machines.
     */
    public MachineStatsResponse getGlobalStats() {
        MachineStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        return MachineStatsResponse.builder()
                .totalMachines(stats.getTotalMachines())
                .machinesByStatus(stats.getMachinesByStatus())
                .runningMachines(stats.getMachinesByStatus().getOrDefault("RUNNING", 0L))
                .stoppedMachines(stats.getMachinesByStatus().getOrDefault("STOPPED", 0L))
                .maintenanceMachines(stats.getMachinesByStatus().getOrDefault("MAINTENANCE", 0L))
                .lastUpdated(stats.getLastUpdated())
                .build();
    }

    /**
     * Traite un événement machine reçu depuis Kafka.
     */
    @Transactional
    public void processEvent(MachineEvent event) {
        log.info("Processing machine event: type={}, machineId={}, status={}",
                event.getEventType(), event.getMachineId(), event.getStatus());

        MachineStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        switch (event.getEventType()) {
            case "CREATED":
                stats.incrementStatus(event.getStatus());
                break;

            case "DELETED":
                stats.decrementStatus(event.getStatus());
                break;

            case "STATUS_CHANGED":
                if (event.getPreviousStatus() != null && event.getStatus() != null) {
                    stats.updateStatus(event.getPreviousStatus(), event.getStatus());
                }
                break;

            case "UPDATED":
                // Traiter uniquement si le statut a changé
                if (event.getPreviousStatus() != null && 
                    !event.getPreviousStatus().equals(event.getStatus())) {
                    stats.updateStatus(event.getPreviousStatus(), event.getStatus());
                }
                break;

            default:
                log.warn("Unknown machine event type: {}", event.getEventType());
                return;
        }

        repository.save(stats);
        log.info("Machine stats updated: totalMachines={}, byStatus={}",
                stats.getTotalMachines(), stats.getMachinesByStatus());
    }

    /**
     * Crée des statistiques initiales vides.
     */
    private MachineStats createInitialStats() {
        return MachineStats.builder()
                .id(GLOBAL_STATS_ID)
                .totalMachines(0L)
                .machinesByStatus(new HashMap<>())
                .version(0L)
                .build();
    }
}
