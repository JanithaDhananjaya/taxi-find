package com.uberapp.tripservice.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published to RabbitMQ when a rider creates a new trip.
 *
 * Consumed by notification-service to alert nearby drivers.
 *
 * Routing key: "trip.requested" → trip.requested.queue
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripRequestedEvent {
    private UUID tripId;
    private UUID riderId;
    private String pickupLocation;
    private String destination;
    private LocalDateTime requestedAt;
}
