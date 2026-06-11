package com.uberapp.tripservice.dto.response;

import com.uberapp.tripservice.entity.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripResponse {
    private UUID id;
    private UUID riderId;
    private UUID driverId;
    private String pickupLocation;
    private String destination;
    private TripStatus status;
    private Double estimatedFare;
    private Double actualFare;
    private LocalDateTime requestedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
