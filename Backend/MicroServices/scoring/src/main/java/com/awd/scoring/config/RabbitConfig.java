package com.awd.scoring.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Asynchronous scenario: MS2 (producer) publishes on the topic exchange "eco.events",
 * MS4 (consumer) reads its own queue bound with the routing key "submission.approved".
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_NAME = "eco.events";
    public static final String QUEUE_SUBMISSION_APPROVED = "scoring.submission-approved";
    public static final String ROUTING_KEY = "submission.approved";

    /** Same declaration as MS2 (durable, not auto-delete): whoever starts first creates it. */
    @Bean
    public TopicExchange ecoEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    /** Durable queue of MS4: the events are kept while MS4 is stopped. */
    @Bean
    public Queue submissionApprovedQueue() {
        return new Queue(QUEUE_SUBMISSION_APPROVED, true);
    }

    @Bean
    public Binding submissionApprovedBinding(Queue submissionApprovedQueue, TopicExchange ecoEventsExchange) {
        return BindingBuilder.bind(submissionApprovedQueue).to(ecoEventsExchange).with(ROUTING_KEY);
    }

    /**
     * JSON converter. MS2 sends the header __TypeId__ = com.awd.challenge.dto.SubmissionReviewedEvent,
     * a class that does not exist in MS4. With TypePrecedence.INFERRED, this header is ignored and the
     * JSON is converted into the type of the @RabbitListener parameter (SubmissionApprovedEvent).
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
