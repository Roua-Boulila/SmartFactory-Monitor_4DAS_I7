package com.smartfactory.alertservice.kafka;

import com.smartfactory.alertservice.dto.kafka.AlertStatusEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Producteur Kafka : publie les changements de statut d'alertes sur {@code alert.events}.
 */
@Component
@RequiredArgsConstructor
public class AlertStatusProducer {

    private static final Logger log = LoggerFactory.getLogger(AlertStatusProducer.class);

    private final KafkaTemplate<String, AlertStatusEvent> kafkaTemplate;

    @Value("${alert.kafka.topic.alert-events:alert.events}")
    private String alertEventsTopic;

    public void publishStatusChange(AlertStatusEvent event) {
        String key = String.valueOf(event.getMachineId());
        kafkaTemplate.send(alertEventsTopic, key, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish alert.events for alertId={}: {}",
                        event.getAlertId(), ex.getMessage(), ex);
            } else {
                log.info("alert.events published: alertId={}, status={}, partition={}, offset={}",
                        event.getAlertId(), event.getNewStatus(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
