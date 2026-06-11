package com.uberapp.tripservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology for trip-service.
 *
 * Pattern: Topic Exchange
 *   A topic exchange routes messages by matching the routing key against
 *   binding patterns. We use exact keys here (no wildcards) for clarity,
 *   but topic gives us flexibility to add patterns like "trip.*" later.
 *
 *   trip.exchange
 *       │── trip.requested  ──▶  trip.requested.queue  (notification-service consumes)
 *       └── trip.completed  ──▶  trip.completed.queue  (notification-service consumes)
 *
 * Durability: queues are durable (survive broker restart); messages are
 * persistent by default when sent via RabbitTemplate with Jackson converter.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE            = "trip.exchange";
    public static final String TRIP_REQUESTED_QUEUE = "trip.requested.queue";
    public static final String TRIP_COMPLETED_QUEUE = "trip.completed.queue";
    public static final String ROUTING_KEY_REQUESTED = "trip.requested";
    public static final String ROUTING_KEY_COMPLETED = "trip.completed";

    @Bean
    public TopicExchange tripExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue tripRequestedQueue() {
        return new Queue(TRIP_REQUESTED_QUEUE, true); // durable
    }

    @Bean
    public Queue tripCompletedQueue() {
        return new Queue(TRIP_COMPLETED_QUEUE, true); // durable
    }

    @Bean
    public Binding tripRequestedBinding(Queue tripRequestedQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(tripRequestedQueue).to(tripExchange).with(ROUTING_KEY_REQUESTED);
    }

    @Bean
    public Binding tripCompletedBinding(Queue tripCompletedQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(tripCompletedQueue).to(tripExchange).with(ROUTING_KEY_COMPLETED);
    }

    /**
     * Use Spring Boot's auto-configured ObjectMapper (which already has JavaTimeModule
     * registered) so LocalDateTime fields serialize as ISO-8601 strings, not arrays.
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * Override the default RabbitTemplate to use the Jackson converter.
     * Without this, convertAndSend() falls back to Java serialization.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
