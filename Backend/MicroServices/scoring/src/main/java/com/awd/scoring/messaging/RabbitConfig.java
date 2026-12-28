package com.awd.scoring.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topology on the CONSUMER side (MS4 scoring).
 *
 * Rule: the producer owns the exchange, each consumer owns ITS queue.
 * MS2 (challenge) publishes on "eco.events" and does not know who listens;
 * MS4 declares its own queue, binds it with "submission.approved" and adds a dead-letter queue:
 *
 *   MS2 --publish--> [topic exchange "eco.events"]
 *                          | binding "submission.approved"
 *                          v
 *                [queue "scoring.submission-approved"] --> SubmissionApprovedListener
 *                          | message rejected (not requeued)
 *                          v
 *   [direct exchange "eco.events.dlx"] --> [queue "scoring.submission-approved.dlq"]
 *
 * All the declarations are idempotent: RabbitAdmin creates them at the first connection.
 */
@Configuration
public class RabbitConfig {

    /** Topic exchange of all the EcoSchool business events (owned by the producers, same declaration as MS2). */
    public static final String EXCHANGE_NAME = "eco.events";

    /** Routing key: <entity>.<fact in the past tense>. */
    public static final String ROUTING_KEY = "submission.approved";

    /** Queue owned by MS4: <service>.<event>. */
    public static final String QUEUE_SUBMISSION_APPROVED = "scoring.submission-approved";

    /** Dead-letter: where the rejected messages go (unreadable message, processing error). */
    public static final String DEAD_LETTER_EXCHANGE = "eco.events.dlx";
    public static final String DEAD_LETTER_QUEUE = QUEUE_SUBMISSION_APPROVED + ".dlq";

    @Bean
    public TopicExchange ecoEventsExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false); // durable, not auto-deleted
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(QUEUE_SUBMISSION_APPROVED);
    }

    /** Durable queue (survives a RabbitMQ restart, keeps the events while MS4 is stopped), linked to the DLX. */
    @Bean
    public Queue submissionApprovedQueue() {
        return QueueBuilder.durable(QUEUE_SUBMISSION_APPROVED)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QUEUE_SUBMISSION_APPROVED)
                .build();
    }

    @Bean
    public Binding submissionApprovedBinding(Queue submissionApprovedQueue, TopicExchange ecoEventsExchange) {
        return BindingBuilder.bind(submissionApprovedQueue).to(ecoEventsExchange).with(ROUTING_KEY);
    }

    /**
     * Messages in JSON, with the ObjectMapper of Spring Boot.
     * MS2 sends the header __TypeId__ = com.awd.challenge.dto.SubmissionReviewedEvent, a class that does not
     * exist in MS4: with TypePrecedence.INFERRED this header is ignored and the JSON is converted into the
     * type of the @RabbitListener parameter (SubmissionApprovedEvent).
     */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
