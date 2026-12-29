package com.example.spare_parts_service.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${spare-parts.kafka.topic.spare-parts-events:spare-parts.events}")
    private String sparePartsTopic;

    @Bean
    public NewTopic sparePartsTopic() {
        return TopicBuilder.name(sparePartsTopic).partitions(3).replicas(1).build();
    }
}
