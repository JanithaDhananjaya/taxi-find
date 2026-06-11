package com.uberapp.tripservice.messaging.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published to RabbitMQ when a trip reaches COMPLETED status.
 *
 * Consumed by notification-service to send a receipt to the rider.
 *
 * Routing key: "trip.completed" → trip.completed.queue
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripCompletedEvent {
    private UUID tripId;
    private UUID riderId;
    private UUID driverId;
    private Double actualFare;
    private LocalDateTime completedAt;
}
