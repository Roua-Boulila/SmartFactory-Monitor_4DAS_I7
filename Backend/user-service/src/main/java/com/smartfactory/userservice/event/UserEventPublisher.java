package com.smartfactory.userservice.event;

import com.smartfactory.userservice.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@ConditionalOnProperty(name="app.kafka.enabled", havingValue="true")
public class UserEventPublisher {
 private final KafkaTemplate<String,Object> kafka; private final String topic;
 public UserEventPublisher(KafkaTemplate<String,Object> kafka,@Value("${app.kafka.topic:user-events}") String topic){this.kafka=kafka;this.topic=topic;}
 public void publish(String eventType,User user){kafka.send(topic,String.valueOf(user.getId()),Map.of("eventType",eventType,"userId",user.getId(),"username",user.getUsername(),"email",user.getEmail(),"role",user.getRole().name(),"enabled",user.isEnabled()));}
}
