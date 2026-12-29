package com.smartfactory.analytics.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration Kafka pour analytics-service.
 * 
 * Déclare les topics que le service va consommer.
 * Spring crée automatiquement les topics s'ils n'existent pas encore.
 */
@Configuration
public class KafkaConfig {

    @Value("${analytics.kafka.topic.machine-events}")
    private String machineEventsTopic;

    @Value("${analytics.kafka.topic.telemetry-received}")
    private String telemetryReceivedTopic;

    @Value("${analytics.kafka.topic.alert-created}")
    private String alertCreatedTopic;

    @Value("${analytics.kafka.topic.alert-events}")
    private String alertEventsTopic;

    @Value("${analytics.kafka.topic.spare-parts-events}")
    private String sparePartsEventsTopic;

    @Bean
    public NewTopic machineEventsTopic() {
        return TopicBuilder.name(machineEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic telemetryReceivedTopic() {
        return TopicBuilder.name(telemetryReceivedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic alertCreatedTopic() {
        return TopicBuilder.name(alertCreatedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic alertEventsTopic() {
        return TopicBuilder.name(alertEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic sparePartsEventsTopic() {
        return TopicBuilder.name(sparePartsEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
