package com.smartfactory.alertservice.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Déclaration des topics Kafka.
 * Spring crée automatiquement le topic s'il n'existe pas encore
 * (uniquement si le broker Kafka est accessible au démarrage).
 */
@Configuration
public class KafkaTopicConfig {

    @Value("${alert.kafka.topic.telemetry-received}")
    private String telemetryReceivedTopic;

    @Value("${alert.kafka.topic.alert-created}")
    private String alertCreatedTopic;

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
}
