package com.uberapp.tripservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class MatchTripRequest {

    @NotNull(message = "Driver ID is required")
    private UUID driverId;
}
