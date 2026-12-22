package com.smartfactory.maintenance.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

/** Publie maintenance.completed sur Kafka, uniquement une fois la transaction validee (commit). */
@Component
public class InterventionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(InterventionEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public InterventionEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                      @Value("${app.kafka.topics.maintenance-completed}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInterventionTerminee(InterventionTermineeEvent event) {
        LocalDateTime fin = event.dateFin();
        String completedAt = fin == null ? null : fin.atZone(ZoneId.systemDefault()).toInstant().toString();
        MaintenanceCompletedEvent message = new MaintenanceCompletedEvent(
                UUID.randomUUID().toString(), event.interventionId(), event.idMachine(),
                event.idAlerte(), event.idTechnicien(), completedAt);
        try {
            kafkaTemplate.send(topic, String.valueOf(event.idMachine()), message)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Echec de publication de {} pour l'intervention {}",
                                    topic, event.interventionId(), error);
                        } else {
                            log.info("{} publie pour l'intervention {}", topic, event.interventionId());
                        }
                    });
        } catch (RuntimeException e) {
            // Kafka indisponible : l'intervention reste terminee, seule la notification est perdue
            log.error("Kafka indisponible, {} non publie pour l'intervention {}", topic,
                    event.interventionId(), e);
        }
    }
}
