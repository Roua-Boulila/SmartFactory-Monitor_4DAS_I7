package com.smartfactory.machine.kafka;

import com.smartfactory.machine.dto.kafka.MachineEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Producteur Kafka pour publier les événements de machines.
 * 
 * Publie sur le topic "machine.events" les événements :
 * - CREATED : nouvelle machine créée
 * - UPDATED : machine modifiée
 * - DELETED : machine supprimée
 * - STATUS_CHANGED : changement de statut
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MachineEventProducer {

    private final KafkaTemplate<String, MachineEvent> kafkaTemplate;

    @Value("${machine.kafka.topic.machine-events}")
    private String machineEventsTopic;

    /**
     * Publie un événement de machine sur Kafka.
     * La clé de partition est l'ID de la machine pour garantir l'ordre des événements.
     * 
     * @param event l'événement à publier
     */
    public void publishMachineEvent(MachineEvent event) {
        String key = String.valueOf(event.getMachineId());
        
        log.info("Publishing machine event: type={}, machineId={}, status={}", 
                event.getEventType(), event.getMachineId(), event.getStatus());

        CompletableFuture<SendResult<String, MachineEvent>> future =
                kafkaTemplate.send(machineEventsTopic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish machine event: machineId={}, eventType={}, error={}",
                        event.getMachineId(), event.getEventType(), ex.getMessage(), ex);
            } else {
                log.info("Machine event published successfully: machineId={}, eventType={}, partition={}, offset={}",
                        event.getMachineId(), event.getEventType(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
