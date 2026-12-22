package com.smartfactory.maintenance.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    NewTopic alertCreatedTopic(@Value("${app.kafka.topics.alert-created}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic maintenanceCompletedTopic(@Value("${app.kafka.topics.maintenance-completed}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
