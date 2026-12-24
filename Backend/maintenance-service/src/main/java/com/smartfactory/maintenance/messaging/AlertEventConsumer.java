package com.smartfactory.maintenance.messaging;

import com.smartfactory.maintenance.service.InterventionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Ecoute alert.created : une alerte peut declencher la creation d'une intervention corrective. */
@Component
public class AlertEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AlertEventConsumer.class);

    private final InterventionService interventionService;

    public AlertEventConsumer(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @KafkaListener(topics = "${app.kafka.topics.alert-created}")
    public void onAlertCreated(AlertCreatedEvent event) {
        log.info("alert.created recu : {}", event);
        interventionService.creerDepuisAlerte(event);
    }
}
