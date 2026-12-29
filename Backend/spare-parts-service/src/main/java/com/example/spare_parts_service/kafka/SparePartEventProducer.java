package com.example.spare_parts_service.kafka;

import com.example.spare_parts_service.entity.Piece;
import com.example.spare_parts_service.kafka.dto.SparePartEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Publishes spare-part domain events on the {@code spare-parts.events} Kafka topic.
 * All calls are fire-and-forget: a failure logs an error but never blocks the business operation.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SparePartEventProducer {

    private final KafkaTemplate<String, SparePartEvent> kafkaTemplate;

    @Value("${spare-parts.kafka.topic.spare-parts-events:spare-parts.events}")
    private String topic;

    public void publishPartCreated(Piece piece) {
        publish(buildEvent("PART_CREATED", piece, null, null));
    }

    public void publishStockIn(Piece piece, int quantity) {
        publish(buildEvent("STOCK_IN", piece, quantity, null));
        checkLowStock(piece);
    }

    public void publishStockOut(Piece piece, int quantity, Long interventionId) {
        publish(buildEvent("STOCK_OUT", piece, quantity, interventionId));
        checkLowStock(piece);
    }

    public void publishReservationCreated(Piece piece, int quantity, Long interventionId) {
        publish(buildEvent("RESERVATION_CREATED", piece, quantity, interventionId));
        checkLowStock(piece);
    }

    public void publishReservationReleased(Piece piece, int quantity, Long interventionId) {
        publish(buildEvent("RESERVATION_RELEASED", piece, quantity, interventionId));
    }

    // -------------------------------------------------------------------------

    private void checkLowStock(Piece piece) {
        if (piece.getQuantiteDisponible() <= 0) {
            publish(buildEvent("OUT_OF_STOCK", piece, null, null));
        } else if (piece.estEnStockFaible()) {
            publish(buildEvent("LOW_STOCK", piece, null, null));
        }
    }

    private SparePartEvent buildEvent(String eventType, Piece piece,
                                      Integer quantiteModifiee, Long interventionId) {
        return new SparePartEvent(
                eventType,
                piece.getId(),
                piece.getReference(),
                piece.getNom(),
                piece.getQuantiteEnStock(),
                piece.getQuantiteDisponible(),
                piece.getSeuilMinimum(),
                piece.getPrixUnitaire(),
                quantiteModifiee,
                interventionId,
                LocalDateTime.now()
        );
    }

    private void publish(SparePartEvent event) {
        String key = String.valueOf(event.pieceId());
        kafkaTemplate.send(topic, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish spare-parts.events [{}] pieceId={}: {}",
                        event.eventType(), event.pieceId(), ex.getMessage(), ex);
            } else {
                log.info("spare-parts.events published: type={}, pieceId={}, partition={}, offset={}",
                        event.eventType(), event.pieceId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
