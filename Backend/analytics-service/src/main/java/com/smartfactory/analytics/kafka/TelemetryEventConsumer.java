package com.smartfactory.analytics.kafka;

import com.smartfactory.analytics.dto.kafka.TelemetryEvent;
import com.smartfactory.analytics.service.EventStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka pour les événements de télémétrie.
 * 
 * Écoute le topic "telemetry.received" publié par event-service.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TelemetryEventConsumer {

    private final EventStatsService eventStatsService;

    @KafkaListener(
            topics = "${analytics.kafka.topic.telemetry-received}",
            properties = "spring.json.value.default.type=com.smartfactory.analytics.dto.kafka.TelemetryEvent",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload TelemetryEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received telemetry event from topic telemetry.received: partition={}, offset={}, eventId={}, machineId={}",
                partition, offset, event.getEventId(), event.getMachineId());

        try {
            eventStatsService.processEvent(event);
        } catch (Exception ex) {
            log.error("Error processing telemetry event: eventId={}, machineId={}, error={}",
                    event.getEventId(), event.getMachineId(), ex.getMessage(), ex);
            // En production, prévoir un Dead Letter Topic (DLT)
        }
    }
}
