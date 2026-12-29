package com.smartfactory.analytics.kafka;

import com.smartfactory.analytics.dto.kafka.SparePartEvent;
import com.smartfactory.analytics.service.SparePartStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka pour les événements de pièces de rechange.
 * 
 * Écoute le topic "spare-parts.events" publié par spare-parts-service.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SparePartEventConsumer {

    private final SparePartStatsService sparePartStatsService;

    @KafkaListener(
            topics = "${analytics.kafka.topic.spare-parts-events}",
            properties = "spring.json.value.default.type=com.smartfactory.analytics.dto.kafka.SparePartEvent",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload SparePartEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received spare part event from topic spare-parts.events: partition={}, offset={}, partId={}, eventType={}",
                partition, offset, event.getPartId(), event.getEventType());

        try {
            sparePartStatsService.processEvent(event);
        } catch (Exception ex) {
            log.error("Error processing spare part event: partId={}, eventType={}, error={}",
                    event.getPartId(), event.getEventType(), ex.getMessage(), ex);
            // En production, prévoir un Dead Letter Topic (DLT)
        }
    }
}
