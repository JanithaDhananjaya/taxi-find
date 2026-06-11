package com.uberapp.notificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mirror of trip-service's TripCompletedEvent.
 * See TripRequestedEvent for the note on why events are duplicated per service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripCompletedEvent {
    private UUID tripId;
    private UUID riderId;
    private UUID driverId;
    private Double actualFare;
    private LocalDateTime completedAt;
}
