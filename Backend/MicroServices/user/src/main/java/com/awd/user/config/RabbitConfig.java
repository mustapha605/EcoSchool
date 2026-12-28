package com.awd.user.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Producer side: user-service owns the exchange "user.events" (user.created, user.deactivated).
 * Without these beans the exchange did not exist and RabbitTemplate used the default
 * SimpleMessageConverter, which refuses the UserEvent record (not Serializable).
 */
@Configuration
public class RabbitConfig {

    public static final String USER_EVENTS_EXCHANGE = "user.events";

    /** Declared by RabbitAdmin at the first connection: durable, not auto-deleted. */
    @Bean
    public TopicExchange userEventsExchange() {
        return new TopicExchange(USER_EVENTS_EXCHANGE, true, false);
    }

    /** Messages in JSON, with the ObjectMapper of Spring Boot (dates in ISO format). */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
