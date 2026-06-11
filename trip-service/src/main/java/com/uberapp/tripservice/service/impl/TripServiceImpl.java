package com.uberapp.tripservice.service.impl;

import com.uberapp.tripservice.dto.request.CreateTripRequest;
import com.uberapp.tripservice.dto.request.MatchTripRequest;
import com.uberapp.tripservice.dto.response.TripResponse;
import com.uberapp.tripservice.dto.response.UserResponse;
import com.uberapp.tripservice.entity.Trip;
import com.uberapp.tripservice.entity.TripStatus;
import com.uberapp.tripservice.exception.InvalidTripStatusException;
import com.uberapp.tripservice.exception.TripNotFoundException;
import com.uberapp.tripservice.exception.UserServiceException;
import com.uberapp.tripservice.messaging.TripEventPublisher;
import com.uberapp.tripservice.messaging.event.TripCompletedEvent;
import com.uberapp.tripservice.messaging.event.TripRequestedEvent;
import com.uberapp.tripservice.repository.TripRepository;
import com.uberapp.tripservice.service.TripService;
import com.uberapp.tripservice.service.UserVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final UserVerificationService userVerificationService;
    private final TripEventPublisher tripEventPublisher;

    @Override
    public TripResponse createTrip(CreateTripRequest request, UUID riderId) {
        // riderId comes from the JWT (set by TripController), never from the request body
        verifyRiderExists(riderId);

        Trip trip = Trip.builder()
                .riderId(riderId)
                .pickupLocation(request.getPickupLocation())
                .destination(request.getDestination())
                .estimatedFare(request.getEstimatedFare())
                .status(TripStatus.REQUESTED)
                .build();

        Trip saved = tripRepository.save(trip);

        // Publish event AFTER commit so the DB record definitely exists before consumers react
        tripEventPublisher.publishTripRequested(TripRequestedEvent.builder()
                .tripId(saved.getId())
                .riderId(saved.getRiderId())
                .pickupLocation(saved.getPickupLocation())
                .destination(saved.getDestination())
                .requestedAt(saved.getRequestedAt())
                .build());

        return mapToTripResponse(saved);
    }

    @Override
    public TripResponse getTripById(UUID id) {
        return mapToTripResponse(findTripOrThrow(id));
    }

    @Override
    public List<TripResponse> getTripsByRiderId(UUID riderId) {
        return tripRepository.findByRiderId(riderId)
                .stream()
                .map(this::mapToTripResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TripResponse matchTrip(UUID tripId, MatchTripRequest request) {
        Trip trip = findTripOrThrow(tripId);

        if (trip.getStatus() != TripStatus.REQUESTED) {
            throw new InvalidTripStatusException(
                    "Cannot match trip in status: " + trip.getStatus() + ". Expected: REQUESTED"
            );
        }

        trip.setDriverId(request.getDriverId());
        trip.setStatus(TripStatus.MATCHED);

        return mapToTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse startTrip(UUID tripId) {
        Trip trip = findTripOrThrow(tripId);

        if (trip.getStatus() != TripStatus.MATCHED) {
            throw new InvalidTripStatusException(
                    "Cannot start trip in status: " + trip.getStatus() + ". Expected: MATCHED"
            );
        }

        trip.setStatus(TripStatus.IN_PROGRESS);
        trip.setStartedAt(LocalDateTime.now());

        return mapToTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse completeTrip(UUID tripId) {
        Trip trip = findTripOrThrow(tripId);

        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new InvalidTripStatusException(
                    "Cannot complete trip in status: " + trip.getStatus() + ". Expected: IN_PROGRESS"
            );
        }

        trip.setStatus(TripStatus.COMPLETED);
        trip.setCompletedAt(LocalDateTime.now());
        // Default actual fare to estimated; fare calculation added in a future phase
        trip.setActualFare(trip.getEstimatedFare());

        Trip saved = tripRepository.save(trip);

        // Publish event AFTER commit
        tripEventPublisher.publishTripCompleted(TripCompletedEvent.builder()
                .tripId(saved.getId())
                .riderId(saved.getRiderId())
                .driverId(saved.getDriverId())
                .actualFare(saved.getActualFare())
                .completedAt(saved.getCompletedAt())
                .build());

        return mapToTripResponse(saved);
    }

    @Override
    public TripResponse cancelTrip(UUID tripId) {
        Trip trip = findTripOrThrow(tripId);

        if (trip.getStatus() == TripStatus.COMPLETED || trip.getStatus() == TripStatus.CANCELLED) {
            throw new InvalidTripStatusException(
                    "Cannot cancel trip in status: " + trip.getStatus()
            );
        }

        trip.setStatus(TripStatus.CANCELLED);

        return mapToTripResponse(tripRepository.save(trip));
    }

    // --- Private helpers ---

    private Trip findTripOrThrow(UUID tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException("Trip not found with id: " + tripId));
    }

    /**
     * Delegates to UserVerificationService which has the @CircuitBreaker.
     *
     * Possible outcomes from userVerificationService.getUser():
     *  - UserResponse  → rider exists, service healthy → proceed
     *  - null          → circuit is open or service is down → reject with 503-style error
     *  - throws UserServiceException("Rider not found") → 404 on user-service → reject with that message
     */
    private void verifyRiderExists(UUID riderId) {
        UserResponse user = userVerificationService.getUser(riderId);
        if (user == null) {
            throw new UserServiceException(
                    "User Service is currently unavailable. Cannot verify rider. Please try again later."
            );
        }
    }

    private TripResponse mapToTripResponse(Trip trip) {
        return TripResponse.builder()
                .id(trip.getId())
                .riderId(trip.getRiderId())
                .driverId(trip.getDriverId())
                .pickupLocation(trip.getPickupLocation())
                .destination(trip.getDestination())
                .status(trip.getStatus())
                .estimatedFare(trip.getEstimatedFare())
                .actualFare(trip.getActualFare())
                .requestedAt(trip.getRequestedAt())
                .startedAt(trip.getStartedAt())
                .completedAt(trip.getCompletedAt())
                .build();
    }
}
