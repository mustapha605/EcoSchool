package com.awd.quiz.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ECO_EVENTS_EXCHANGE = "eco.events";
    public static final String QUIZ_PASSED_ROUTING_KEY = "quiz.passed";

    @Bean
    public TopicExchange ecoEvents() {
        return new TopicExchange(ECO_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
