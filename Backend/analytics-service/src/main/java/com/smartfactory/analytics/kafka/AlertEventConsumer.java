package com.smartfactory.analytics.kafka;

import com.smartfactory.analytics.dto.kafka.AlertCreatedEvent;
import com.smartfactory.analytics.dto.kafka.AlertStatusEvent;
import com.smartfactory.analytics.service.AlertStatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka pour les événements d'alertes.
 * 
 * Écoute deux topics :
 * - "alert.created" : nouvelles alertes créées par alert-service
 * - "alert.events" : changements de statut d'alertes
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertEventConsumer {

    private final AlertStatsService alertStatsService;

    /**
     * Consomme les événements de création d'alertes.
     */
    @KafkaListener(
            topics = "${analytics.kafka.topic.alert-created}",
            properties = "spring.json.value.default.type=com.smartfactory.analytics.dto.kafka.AlertCreatedEvent",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAlertCreated(
            @Payload AlertCreatedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received alert created event from topic alert.created: partition={}, offset={}, alertId={}, machineId={}",
                partition, offset, event.getAlertId(), event.getMachineId());

        try {
            alertStatsService.processAlertCreated(event);
        } catch (Exception ex) {
            log.error("Error processing alert created event: alertId={}, machineId={}, error={}",
                    event.getAlertId(), event.getMachineId(), ex.getMessage(), ex);
            // En production, prévoir un Dead Letter Topic (DLT)
        }
    }

    /**
     * Consomme les événements de changement de statut d'alertes.
     */
    @KafkaListener(
            topics = "${analytics.kafka.topic.alert-events}",
            properties = "spring.json.value.default.type=com.smartfactory.analytics.dto.kafka.AlertStatusEvent",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAlertStatusChange(
            @Payload AlertStatusEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received alert status event from topic alert.events: partition={}, offset={}, alertId={}, eventType={}",
                partition, offset, event.getAlertId(), event.getEventType());

        try {
            alertStatsService.processAlertStatusChange(event);
        } catch (Exception ex) {
            log.error("Error processing alert status event: alertId={}, eventType={}, error={}",
                    event.getAlertId(), event.getEventType(), ex.getMessage(), ex);
            // En production, prévoir un Dead Letter Topic (DLT)
        }
    }
}
