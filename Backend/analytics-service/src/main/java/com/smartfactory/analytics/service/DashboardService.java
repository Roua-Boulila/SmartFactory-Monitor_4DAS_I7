package com.smartfactory.analytics.service;

import com.smartfactory.analytics.dto.response.DashboardResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service d'agrégation des statistiques pour le dashboard global.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final MachineStatsService machineStatsService;
    private final EventStatsService eventStatsService;
    private final AlertStatsService alertStatsService;
    private final SparePartStatsService sparePartStatsService;

    /**
     * Récupère toutes les statistiques pour le dashboard global.
     */
    public DashboardResponse getDashboard() {
        log.info("Generating global dashboard");

        return DashboardResponse.builder()
                .machineStats(machineStatsService.getGlobalStats())
                .eventStats(eventStatsService.getGlobalStats())
                .alertStats(alertStatsService.getGlobalStats())
                .sparePartStats(sparePartStatsService.getGlobalStats())
                .generatedAt(LocalDateTime.now())
                .build();
    }
}
