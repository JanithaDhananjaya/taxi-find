package com.uberapp.tripservice.service;

import com.uberapp.tripservice.dto.request.CreateTripRequest;
import com.uberapp.tripservice.dto.request.MatchTripRequest;
import com.uberapp.tripservice.dto.response.TripResponse;

import java.util.List;
import java.util.UUID;


public interface TripService {
    /**
     * @param request  trip details from the request body
     * @param riderId  extracted from the JWT — guaranteed to match the authenticated user
     */
    TripResponse createTrip(CreateTripRequest request, UUID riderId);
    TripResponse getTripById(UUID id);
    List<TripResponse> getTripsByRiderId(UUID riderId);
    TripResponse matchTrip(UUID tripId, MatchTripRequest request);
    TripResponse startTrip(UUID tripId);
    TripResponse completeTrip(UUID tripId);
    TripResponse cancelTrip(UUID tripId);
}
