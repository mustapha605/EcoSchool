package com.awd.user.event;

import com.awd.user.config.RabbitConfig;
import com.awd.user.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class UserEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;
    public UserEventPublisher(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }
    public void publish(String type, UserProfile user) {
        try { rabbitTemplate.convertAndSend(RabbitConfig.USER_EVENTS_EXCHANGE, type, new UserEvent(type, user.getId(), user.getKeycloakId(), user.getEmail(), user.getRole(), Instant.now())); }
        // a broker or conversion problem must never cancel the profile operation itself
        catch (AmqpException | IllegalArgumentException ex) { log.warn("Unable to publish {} for user {}", type, user.getId(), ex); }
    }
}
