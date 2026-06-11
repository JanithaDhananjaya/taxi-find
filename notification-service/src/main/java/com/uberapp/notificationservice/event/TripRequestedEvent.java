package com.uberapp.notificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mirror of trip-service's TripRequestedEvent.
 *
 * Both services define this class independently — they share the JSON contract
 * (field names and types), not the Java class. This is intentional: services
 * must not share a common library for domain events because it creates tight
 * coupling between deployment cycles.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripRequestedEvent {
    private UUID tripId;
    private UUID riderId;
    private String pickupLocation;
    private String destination;
    private LocalDateTime requestedAt;
}
