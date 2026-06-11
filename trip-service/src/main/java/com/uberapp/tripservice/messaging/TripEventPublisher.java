package com.uberapp.tripservice.messaging;

import com.uberapp.tripservice.messaging.event.TripCompletedEvent;
import com.uberapp.tripservice.messaging.event.TripRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes trip domain events to RabbitMQ.
 *
 * Role: PRODUCER
 *   trip-service publishes → RabbitMQ routes → notification-service consumes
 *
 * Why a separate class?
 *   Keeps TripServiceImpl focused on business logic. If we later switch from
 *   RabbitMQ to Kafka or a different broker, only this class changes.
 *
 * Failure handling:
 *   Publishing is best-effort. If RabbitMQ is temporarily down, the trip DB
 *   record is already committed and the caller is informed via a log warning.
 *   For guaranteed delivery in production, use publisher confirms or the
 *   transactional outbox pattern.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TripEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishTripRequested(TripRequestedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_REQUESTED,
                    event
            );
            log.debug("Published TripRequestedEvent for tripId={}", event.getTripId());
        } catch (Exception e) {
            // Do not let a messaging failure roll back the trip creation
            log.warn("Failed to publish TripRequestedEvent for tripId={}: {}", event.getTripId(), e.getMessage());
        }
    }

    public void publishTripCompleted(TripCompletedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_COMPLETED,
                    event
            );
            log.debug("Published TripCompletedEvent for tripId={}", event.getTripId());
        } catch (Exception e) {
            log.warn("Failed to publish TripCompletedEvent for tripId={}: {}", event.getTripId(), e.getMessage());
        }
    }
}
