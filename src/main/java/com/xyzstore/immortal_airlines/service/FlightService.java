package com.xyzstore.immortal_airlines.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyzstore.immortal_airlines.model.Aircraft;
import com.xyzstore.immortal_airlines.model.Flight;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xyzstore.immortal_airlines.model.*;
import com.xyzstore.immortal_airlines.repository.AircraftRepository;
import com.xyzstore.immortal_airlines.repository.FlightRepository;
import com.xyzstore.immortal_airlines.repository.SeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class FlightService {

    private static final Logger logger = LoggerFactory.getLogger(FlightService.class);

    private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final SeatRepository seatRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public FlightService(FlightRepository flightRepository, AircraftRepository aircraftRepository, SeatRepository seatRepository) {
        this.flightRepository = flightRepository;
        this.aircraftRepository = aircraftRepository;
        this.seatRepository = seatRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Retrieves all flights from the database.
     */
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    /**
     * Saves a new flight record to the database.
     * @param flight The Flight entity to be saved.
     * @return The saved Flight entity.
     */
    public Flight saveFlight(Flight flight) {
        return flightRepository.save(flight);
    }

    public void createSeatsForFlight(Flight flight, Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Aircraft not found with ID: " + aircraftId));
        try {
            Map<String, Integer> seatConfig = objectMapper.readValue(aircraft.getSeatConfiguration(), new TypeReference<Map<String, Integer>>() {});
            for (Map.Entry<String, Integer> entry : seatConfig.entrySet()) {
                SeatClass seatClass = SeatClass.valueOf(entry.getKey());
                int numberOfSeats = entry.getValue();
                for (int i = 1; i <= numberOfSeats; i++) {
                    Seat seat = new Seat();
                    seat.setFlight(flight);
                    seat.setSeatNumber(seatClass.name().charAt(0) + String.valueOf(i));
                    seat.setSeatClass(seatClass);
                    seat.setBooked(false);
                    seatRepository.save(seat);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse seat configuration", e);
        }
    }

    public Flight updateFlightStatus(Long flightId, com.xyzstore.immortal_airlines.model.FlightStatus status) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Flight not found with ID: " + flightId));
        flight.setStatus(status);
        return flightRepository.save(flight);
    }

    public org.springframework.data.domain.Page<Flight> searchFlights(String origin, String destination, java.time.LocalDate departureDate, org.springframework.data.domain.Pageable pageable) {
        logger.info("Searching flights from {} to {} on {} with pagination: {}", origin, destination, departureDate, pageable);
        try {
            java.time.LocalDateTime startOfDay = departureDate.atStartOfDay();
            java.time.LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
            org.springframework.data.domain.Page<Flight> flights = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(origin, destination, startOfDay, endOfDay, pageable);
            logger.info("Found {} flights out of {} total", flights.getNumberOfElements(), flights.getTotalElements());
            return flights;
        } catch (Exception e) {
            logger.error("Error searching flights: ", e);
            throw new RuntimeException("Failed to search flights", e);
        }
    }

    public List<Seat> getSeatsForFlight(Long flightId) {
        return seatRepository.findByFlightId(flightId);
    }
}