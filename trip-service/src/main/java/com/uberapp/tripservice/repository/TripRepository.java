package com.uberapp.tripservice.repository;

import com.uberapp.tripservice.entity.Trip;
import com.uberapp.tripservice.entity.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {
    List<Trip> findByRiderId(UUID riderId);
    List<Trip> findByDriverId(UUID driverId);
    List<Trip> findByStatus(TripStatus status);
}
