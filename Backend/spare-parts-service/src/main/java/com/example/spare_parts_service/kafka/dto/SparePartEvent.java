package com.example.spare_parts_service.kafka.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Événement Kafka publié par spare-parts-service sur le topic {@code spare-parts.events}.
 * Consommateur : analytics-service.
 */
public record SparePartEvent(
        String eventType,       // PART_CREATED, STOCK_IN, STOCK_OUT, LOW_STOCK, OUT_OF_STOCK, RESERVATION_CREATED, RESERVATION_RELEASED
        Long pieceId,
        String reference,
        String nom,
        Integer quantiteEnStock,
        Integer quantiteDisponible,
        Integer seuilMinimum,
        BigDecimal prixUnitaire,
        Integer quantiteModifiee, // quantity involved in the operation (null for PART_CREATED)
        Long interventionId,      // null unless linked to an intervention
        LocalDateTime timestamp
) {}
