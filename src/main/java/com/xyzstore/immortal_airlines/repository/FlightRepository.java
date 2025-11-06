package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByOriginAndDestination(String origin, String destination);

    List<Flight> findByOriginAndDestinationAndDepartureTimeBetween(String origin, String destination, java.time.LocalDateTime startOfDay, java.time.LocalDateTime endOfDay);

    Page<Flight> findByOriginAndDestinationAndDepartureTimeBetween(String origin, String destination, java.time.LocalDateTime startOfDay, java.time.LocalDateTime endOfDay, Pageable pageable);

    List<Flight> findByOriginAndDepartureTimeBetween(String origin, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);

    Page<Flight> findByDepartureTimeBetween(java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, Pageable pageable);

    // This one looks correct:
    Flight findByFlightNumber(String flightNumber);
}