package com.uberapp.notificationservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ErrorHandler;

/**
 * RabbitMQ topology for notification-service.
 *
 * Must match trip-service's RabbitMQConfig exactly (same exchange name, queue names,
 * routing keys) — RabbitMQ is the source of truth, but if both services declare the
 * topology Spring AMQP will assert it exists and create it if missing.
 *
 * Role: CONSUMER
 *   trip-service publishes → RabbitMQ → notification-service consumes
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE             = "trip.exchange";
    public static final String TRIP_REQUESTED_QUEUE = "trip.requested.queue";
    public static final String TRIP_COMPLETED_QUEUE = "trip.completed.queue";
    public static final String ROUTING_KEY_REQUESTED = "trip.requested";
    public static final String ROUTING_KEY_COMPLETED  = "trip.completed";

    @Bean
    public TopicExchange tripExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue tripRequestedQueue() {
        return new Queue(TRIP_REQUESTED_QUEUE, true);
    }

    @Bean
    public Queue tripCompletedQueue() {
        return new Queue(TRIP_COMPLETED_QUEUE, true);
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
     * Use Spring Boot's ObjectMapper so LocalDateTime deserializes correctly from ISO-8601.
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * Configure the listener container factory with:
     *  - Jackson converter: deserialize JSON messages into event POJOs
     *  - Custom error handler: log deserialization/processing errors and discard
     *    the bad message instead of crashing the consumer thread or requeueing forever.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);

        // On error: log and discard (nack without requeue) so a poison message
        // doesn't block the queue. In production, route to a dead-letter queue instead.
        factory.setErrorHandler(buildErrorHandler());

        return factory;
    }

    private ErrorHandler buildErrorHandler() {
        return t -> {
            // ListenerExecutionFailedException wraps the root cause
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            System.err.println("[RabbitMQ] Message processing failed — discarding. Cause: "
                    + cause.getClass().getSimpleName() + ": " + cause.getMessage());
        };
    }
}
