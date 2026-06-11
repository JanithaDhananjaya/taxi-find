package com.uberapp.tripservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Request body for creating a new trip.
 *
 * riderId is intentionally NOT accepted here — it is extracted from the
 * validated JWT token in the controller. This prevents a malicious user
 * from creating trips on behalf of another rider by spoofing the riderId.
 */
@Data
public class CreateTripRequest {

    @NotBlank(message = "Pickup location is required")
    private String pickupLocation;

    @NotBlank(message = "Destination is required")
    private String destination;

    @Positive(message = "Estimated fare must be positive")
    private Double estimatedFare;
}
