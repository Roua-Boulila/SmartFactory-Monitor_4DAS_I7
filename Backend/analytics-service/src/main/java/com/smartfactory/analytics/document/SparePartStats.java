package com.smartfactory.analytics.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Document MongoDB stockant les statistiques des pièces de rechange.
 * 
 * Mis à jour à chaque événement Kafka provenant de spare-parts-service :
 * - Ajout de stock
 * - Retrait de stock
 * - Pièce en stock faible
 * - Réservation/Libération
 */
@Document(collection = "spare_part_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SparePartStats {

    /**
     * Identifiant unique du document.
     * Pour les stats globales, on utilise "global" comme ID.
     */
    @Id
    private String id;

    /**
     * Nombre total de références de pièces dans le système.
     */
    private Long totalParts;

    /**
     * Nombre de pièces en stock faible (stock ≤ seuil minimum).
     */
    private Long lowStockParts;

    /**
     * Nombre de pièces en rupture de stock (stock = 0).
     */
    private Long outOfStockParts;

    /**
     * Nombre total de mouvements de stock enregistrés.
     */
    private Long totalMovements;

    /**
     * Nombre total de réservations actives.
     */
    private Long activeReservations;

    /**
     * Date de dernière mise à jour des statistiques.
     */
    @LastModifiedDate
    private LocalDateTime lastUpdated;

    /**
     * Incrémente le compteur de pièces en stock faible.
     */
    public void incrementLowStock() {
        lowStockParts++;
    }

    /**
     * Décrémente le compteur de pièces en stock faible.
     */
    public void decrementLowStock() {
        if (lowStockParts > 0) {
            lowStockParts--;
        }
    }

    /**
     * Incrémente le compteur de pièces en rupture.
     */
    public void incrementOutOfStock() {
        outOfStockParts++;
    }

    /**
     * Décrémente le compteur de pièces en rupture.
     */
    public void decrementOutOfStock() {
        if (outOfStockParts > 0) {
            outOfStockParts--;
        }
    }

    /**
     * Incrémente le compteur de mouvements.
     */
    public void incrementMovements() {
        totalMovements++;
    }

    /**
     * Incrémente le compteur de réservations actives.
     */
    public void incrementActiveReservations() {
        activeReservations++;
    }

    /**
     * Décrémente le compteur de réservations actives.
     */
    public void decrementActiveReservations() {
        if (activeReservations > 0) {
            activeReservations--;
        }
    }
}
