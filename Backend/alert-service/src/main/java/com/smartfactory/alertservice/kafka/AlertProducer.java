package com.smartfactory.alertservice.kafka;

import com.smartfactory.alertservice.dto.kafka.AlertCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Producteur Kafka : publie les événements d'alerte sur {@code alert.created}.
 */
@Component
@RequiredArgsConstructor
public class AlertProducer {

    private static final Logger log = LoggerFactory.getLogger(AlertProducer.class);

    private final KafkaTemplate<String, AlertCreatedEvent> kafkaTemplate;

    @Value("${alert.kafka.topic.alert-created}")
    private String alertCreatedTopic;

    /**
     * Publie un événement {@link AlertCreatedEvent} sur le topic {@code alert.created}.
     * La clé de partition est l'identifiant de la machine (garantit que les alertes
     * d'une même machine arrivent dans le même ordre).
     *
     * @param event l'événement à publier
     */
    public void publishAlertCreated(AlertCreatedEvent event) {
        String key = String.valueOf(event.getMachineId());
        CompletableFuture<SendResult<String, AlertCreatedEvent>> future =
                kafkaTemplate.send(alertCreatedTopic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Échec de la publication Kafka pour alertId={} : {}",
                        event.getAlertId(), ex.getMessage(), ex);
            } else {
                log.info("Événement alert.created publié : alertId={}, partition={}, offset={}",
                        event.getAlertId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
