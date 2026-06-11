package com.uberapp.tripservice.controller;

import com.uberapp.tripservice.dto.request.CreateTripRequest;
import com.uberapp.tripservice.dto.request.MatchTripRequest;
import com.uberapp.tripservice.dto.response.TripResponse;
import com.uberapp.tripservice.security.JwtUserDetails;
import com.uberapp.tripservice.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    /**
     * Creates a new trip request.
     *
     * Security improvement from Phase 1: riderId is no longer accepted in the
     * request body. Instead, it is extracted from the validated JWT via
     * @AuthenticationPrincipal. This guarantees a user can only create trips
     * for themselves — a spoofed riderId in the body would be silently ignored.
     */
    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @Valid @RequestBody CreateTripRequest request,
            @AuthenticationPrincipal JwtUserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tripService.createTrip(request, userDetails.getUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TripResponse> getTripById(@PathVariable UUID id) {
        return ResponseEntity.ok(tripService.getTripById(id));
    }

    @GetMapping("/rider/{riderId}")
    public ResponseEntity<List<TripResponse>> getTripsByRiderId(@PathVariable UUID riderId) {
        return ResponseEntity.ok(tripService.getTripsByRiderId(riderId));
    }

    @PutMapping("/{id}/match")
    public ResponseEntity<TripResponse> matchTrip(
            @PathVariable UUID id,
            @Valid @RequestBody MatchTripRequest request) {
        return ResponseEntity.ok(tripService.matchTrip(id, request));
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<TripResponse> startTrip(@PathVariable UUID id) {
        return ResponseEntity.ok(tripService.startTrip(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<TripResponse> completeTrip(@PathVariable UUID id) {
        return ResponseEntity.ok(tripService.completeTrip(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(@PathVariable UUID id) {
        return ResponseEntity.ok(tripService.cancelTrip(id));
    }
}
