package com.smartfactory.alertservice.kafka;

import com.smartfactory.alertservice.dto.kafka.TelemetryEvent;
import com.smartfactory.alertservice.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka : écoute le topic {@code telemetry.received} publié
 * par l'event-service et délègue le traitement à {@link AnomalyDetectionService}.
 *
 * <p><strong>Contrat attendu :</strong> Le message doit être un JSON
 * désérialisable en {@link TelemetryEvent}. Voir la Javadoc de
 * {@link TelemetryEvent} pour le format exact attendu de l'event-service.</p>
 */
@Component
@RequiredArgsConstructor
public class TelemetryConsumer {

    private static final Logger log = LoggerFactory.getLogger(TelemetryConsumer.class);

    private final AnomalyDetectionService anomalyDetectionService;

    @KafkaListener(
            topics = "${alert.kafka.topic.telemetry-received}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload TelemetryEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Message reçu depuis telemetry.received : partition={}, offset={}, eventId={}",
                partition, offset, event.getEventId());

        try {
            anomalyDetectionService.processEvent(event);
        } catch (Exception ex) {
            // On log l'erreur sans relancer pour ne pas bloquer la partition Kafka.
            // En production, prévoir un Dead Letter Topic (DLT) ou une retry policy.
            log.error("Erreur lors du traitement de l'événement eventId={} : {}",
                    event.getEventId(), ex.getMessage(), ex);
        }
    }
}
