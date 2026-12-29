package com.smartfactory.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de réponse pour les statistiques des pièces de rechange.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SparePartStatsResponse {

    /**
     * Nombre total de références de pièces.
     */
    private Long totalParts;

    /**
     * Nombre de pièces en stock faible.
     */
    private Long lowStockParts;

    /**
     * Nombre de pièces en rupture de stock.
     */
    private Long outOfStockParts;

    /**
     * Nombre total de mouvements de stock.
     */
    private Long totalMovements;

    /**
     * Nombre de réservations actives.
     */
    private Long activeReservations;

    /**
     * Date de dernière mise à jour.
     */
    private LocalDateTime lastUpdated;
}
