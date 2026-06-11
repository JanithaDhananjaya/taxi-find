package com.uberapp.notificationservice.consumer;

import com.uberapp.notificationservice.config.RabbitMQConfig;
import com.uberapp.notificationservice.event.TripCompletedEvent;
import com.uberapp.notificationservice.event.TripRequestedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

/**
 * Consumes trip events from RabbitMQ and triggers notifications.
 *
 * Role: CONSUMER
 *   Each @RabbitListener method is bound to one queue. Spring AMQP runs a
 *   separate listener thread per queue, so both handlers can process messages
 *   concurrently without blocking each other.
 *
 * Real notifications (SMS, email, push) would be added here in a future phase.
 * For now, structured log messages prove the event flow end-to-end.
 */
@Slf4j
@Service
public class NotificationConsumer {

    /**
     * Triggered when a rider requests a new trip.
     * Real behaviour: query a driver-location service for nearby drivers and push an alert.
     */
    @RabbitListener(queues = RabbitMQConfig.TRIP_REQUESTED_QUEUE)
    public void handleTripRequested(TripRequestedEvent event) {
        log.info("[DRIVER ALERT] Notifying nearby drivers about trip {} from '{}'",
                event.getTripId(), event.getPickupLocation());
        log.debug("[DRIVER ALERT] Full event: riderId={}, destination={}, requestedAt={}",
                event.getRiderId(), event.getDestination(), event.getRequestedAt());
    }

    /**
     * Triggered when a trip is completed.
     * Real behaviour: send a receipt email/SMS to the rider with fare details.
     */
    @RabbitListener(queues = RabbitMQConfig.TRIP_COMPLETED_QUEUE)
    public void handleTripCompleted(TripCompletedEvent event) {
        log.info("[RECEIPT] Sending receipt to rider {} for trip {}. Fare: Rs. {}",
                event.getRiderId(), event.getTripId(), event.getActualFare());
        log.debug("[RECEIPT] Full event: driverId={}, completedAt={}",
                event.getDriverId(), event.getCompletedAt());
    }
}
