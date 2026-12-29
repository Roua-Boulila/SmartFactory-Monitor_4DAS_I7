package com.smartfactory.event.messaging;

import com.smartfactory.event.model.Event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Implémentation Kafka de {@link EventPublisher}.
 *
 * <p>Publie une mesure sur le topic {@code telemetry.received} en utilisant
 * l'identifiant de la machine comme clé de partition pour garantir l'ordre
 * des mesures d'une même machine.</p>
 *
 * <p>Topic consommé par : alert-service, analytics-service.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, TelemetryEventPayload> kafkaTemplate;

    @Value("${event.kafka.topic.telemetry-received:telemetry.received}")
    private String telemetryTopic;

    @Override
    public boolean publish(Event event) {
        TelemetryEventPayload payload = new TelemetryEventPayload(
                event.getId(),
                event.getSensor().getMachineId(),
                event.getSensor().getType(),
                event.getValue(),
                event.getTimestamp()
        );

        String key = String.valueOf(event.getSensor().getMachineId());

        try {
            CompletableFuture<SendResult<String, TelemetryEventPayload>> future =
                    kafkaTemplate.send(telemetryTopic, key, payload);

            // Attente synchrone courte (5 s) pour détecter les erreurs immédiates.
            // En production, utiliser la version async pure avec un DLT.
            future.get(5, TimeUnit.SECONDS);

            log.info("Telemetry event published: eventId={}, machineId={}, topic={}",
                    event.getId(), event.getSensor().getMachineId(), telemetryTopic);
            return true;

        } catch (Exception ex) {
            log.error("Failed to publish telemetry event eventId={}: {}",
                    event.getId(), ex.getMessage(), ex);
            return false;
        }
    }
}
