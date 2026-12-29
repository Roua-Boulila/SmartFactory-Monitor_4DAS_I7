package com.smartfactory.analytics.kafka;

import com.smartfactory.analytics.dto.kafka.MachineEvent;
import com.smartfactory.analytics.service.MachineStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka pour les événements de machines.
 * 
 * Écoute le topic "machine.events" publié par machine-service.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MachineEventConsumer {

    private final MachineStatsService machineStatsService;

    @KafkaListener(
            topics = "${analytics.kafka.topic.machine-events}",
            properties = "spring.json.value.default.type=com.smartfactory.analytics.dto.kafka.MachineEvent",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload MachineEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received machine event from topic machine.events: partition={}, offset={}, machineId={}, eventType={}",
                partition, offset, event.getMachineId(), event.getEventType());

        try {
            machineStatsService.processEvent(event);
        } catch (Exception ex) {
            log.error("Error processing machine event: machineId={}, eventType={}, error={}",
                    event.getMachineId(), event.getEventType(), ex.getMessage(), ex);
            // En production, prévoir un Dead Letter Topic (DLT)
        }
    }
}
