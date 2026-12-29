package com.smartfactory.machine.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration Kafka pour machine-service.
 * 
 * Déclare le topic "machine.events" qui sera créé automatiquement
 * si Kafka est accessible au démarrage.
 */
@Configuration
public class KafkaConfig {

    @Value("${machine.kafka.topic.machine-events}")
    private String machineEventsTopic;

    @Bean
    public NewTopic machineEventsTopic() {
        return TopicBuilder.name(machineEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
