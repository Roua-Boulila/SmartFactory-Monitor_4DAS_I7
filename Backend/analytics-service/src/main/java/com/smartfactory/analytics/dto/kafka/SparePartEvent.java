package com.smartfactory.analytics.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Événement publié sur le topic "spare-parts.events" par spare-parts-service
 * lors de modifications du stock de pièces de rechange.
 * 
 * Types d'événements :
 * - PART_CREATED : nouvelle pièce créée
 * - STOCK_IN : entrée de stock
 * - STOCK_OUT : sortie de stock
 * - LOW_STOCK : stock faible détecté
 * - OUT_OF_STOCK : rupture de stock
 * - RESERVATION_CREATED : réservation créée
 * - RESERVATION_RELEASED : réservation libérée
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SparePartEvent {

    /**
     * Type d'événement.
     */
    private String eventType;

    /**
     * Identifiant de la pièce concernée.
     */
    private Long partId;

    /**
     * Référence de la pièce.
     */
    private String partReference;

    /**
     * Nom de la pièce.
     */
    private String partName;

    /**
     * Quantité en stock actuelle.
     */
    private Integer quantityInStock;

    /**
     * Quantité réservée.
     */
    private Integer quantityReserved;

    /**
     * Quantité disponible (stock - réservé).
     */
    private Integer quantityAvailable;

    /**
     * Seuil minimum.
     */
    private Integer minimumThreshold;

    /**
     * Quantité du mouvement (pour STOCK_IN, STOCK_OUT).
     */
    private Integer movementQuantity;

    /**
     * Horodatage de l'événement.
     */
    private LocalDateTime timestamp;
}
