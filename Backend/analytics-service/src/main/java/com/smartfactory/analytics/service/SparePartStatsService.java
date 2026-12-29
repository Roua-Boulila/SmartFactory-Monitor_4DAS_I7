package com.smartfactory.analytics.service;

import com.smartfactory.analytics.document.SparePartStats;
import com.smartfactory.analytics.dto.kafka.SparePartEvent;
import com.smartfactory.analytics.dto.response.SparePartStatsResponse;
import com.smartfactory.analytics.repository.SparePartStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service de gestion des statistiques des pièces de rechange.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SparePartStatsService {

    private static final String GLOBAL_STATS_ID = "global";

    private final SparePartStatsRepository repository;

    /**
     * Récupère les statistiques globales des pièces de rechange.
     */
    public SparePartStatsResponse getGlobalStats() {
        SparePartStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        return SparePartStatsResponse.builder()
                .totalParts(stats.getTotalParts())
                .lowStockParts(stats.getLowStockParts())
                .outOfStockParts(stats.getOutOfStockParts())
                .totalMovements(stats.getTotalMovements())
                .activeReservations(stats.getActiveReservations())
                .lastUpdated(stats.getLastUpdated())
                .build();
    }

    /**
     * Traite un événement de pièce de rechange reçu depuis Kafka.
     */
    @Transactional
    public void processEvent(SparePartEvent event) {
        log.info("Processing spare part event: type={}, partId={}, reference={}",
                event.getEventType(), event.getPartId(), event.getPartReference());

        SparePartStats stats = repository.findById(GLOBAL_STATS_ID)
                .orElseGet(this::createInitialStats);

        switch (event.getEventType()) {
            case "PART_CREATED":
                stats.setTotalParts(stats.getTotalParts() + 1);
                // Vérifier si la nouvelle pièce est en stock faible
                if (event.getQuantityAvailable() != null && 
                    event.getMinimumThreshold() != null &&
                    event.getQuantityAvailable() <= event.getMinimumThreshold()) {
                    stats.incrementLowStock();
                }
                if (event.getQuantityInStock() != null && event.getQuantityInStock() == 0) {
                    stats.incrementOutOfStock();
                }
                break;

            case "STOCK_IN":
            case "STOCK_OUT":
                stats.incrementMovements();
                // Vérifier si le stock est devenu faible ou normal
                updateStockStatus(stats, event);
                break;

            case "LOW_STOCK":
                stats.incrementLowStock();
                break;

            case "OUT_OF_STOCK":
                stats.incrementOutOfStock();
                break;

            case "RESERVATION_CREATED":
                stats.incrementActiveReservations();
                break;

            case "RESERVATION_RELEASED":
                stats.decrementActiveReservations();
                break;

            default:
                log.warn("Unknown spare part event type: {}", event.getEventType());
                return;
        }

        repository.save(stats);
        log.info("Spare part stats updated: totalParts={}, lowStock={}, outOfStock={}",
                stats.getTotalParts(), stats.getLowStockParts(), stats.getOutOfStockParts());
    }

    /**
     * Met à jour les compteurs de stock faible/rupture en fonction des quantités.
     */
    private void updateStockStatus(SparePartStats stats, SparePartEvent event) {
        if (event.getQuantityAvailable() == null || event.getMinimumThreshold() == null) {
            return;
        }

        int available = event.getQuantityAvailable();
        int threshold = event.getMinimumThreshold();

        // Logique simplifiée : ne peut pas déterminer précisément l'état précédent
        // Dans une implémentation complète, il faudrait stocker l'état par pièce
        if (available == 0) {
            stats.incrementOutOfStock();
        } else if (available <= threshold) {
            stats.incrementLowStock();
        }
    }

    /**
     * Crée des statistiques initiales vides.
     */
    private SparePartStats createInitialStats() {
        return SparePartStats.builder()
                .id(GLOBAL_STATS_ID)
                .totalParts(0L)
                .lowStockParts(0L)
                .outOfStockParts(0L)
                .totalMovements(0L)
                .activeReservations(0L)
                .build();
    }
}
