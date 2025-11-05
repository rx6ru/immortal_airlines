package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVICE LAYER: FlightService
 *
 * Handles the business logic for Flight entities.
 * * @Service: Marks this class as a business service, making it a Spring bean.
 */
@Service
public class FlightService {

    private final FlightRepository flightRepository;

    /**
     * Dependency Injection: Spring automatically injects the FlightRepository implementation.
     */
    @Autowired
    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    /**
     * Retrieves all flights from the database.
     * This fulfills the Data Retrieval phase of the project plan.
     *
     * @return A List of all Flight objects.
     */
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }
}