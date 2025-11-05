package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.service.FlightService;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // <-- NEW IMPORT
import org.springframework.web.bind.annotation.*; // <-- Updated to use @PostMapping and @RequestBody

import java.util.List;

@RestController
@RequestMapping("/api/v1/flights")
public class FlightController {

    private final FlightService flightService;
    private final InputSanitizationService sanitizationService;

    @Autowired
    public FlightController(FlightService flightService, InputSanitizationService sanitizationService) {
        this.flightService = flightService;
        this.sanitizationService = sanitizationService;
    }

    /**
     * Endpoint: GET /api/v1/flights
     * Access: Public (Authenticated or Unauthenticated)
     */
    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {
        List<Flight> flights = flightService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/search")
    public ResponseEntity<org.springframework.data.domain.Page<Flight>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate departureDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        // Sanitize input parameters
        String sanitizedOrigin = sanitizationService.sanitizeAirportCode(origin);
        String sanitizedDestination = sanitizationService.sanitizeAirportCode(destination);
        String sanitizedSortBy = sanitizationService.sanitizeText(sortBy);
        String sanitizedSortDirection = sanitizationService.sanitizeText(sortDirection);
        
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.Direction.fromString(sanitizedSortDirection), sanitizedSortBy);
        
        org.springframework.data.domain.Page<Flight> flights = flightService.searchFlights(sanitizedOrigin, sanitizedDestination, departureDate, pageable);
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/{flightId}/seats")
    public ResponseEntity<List<com.xyzstore.immortal_airlines.model.Seat>> getFlightSeats(@PathVariable Long flightId) {
        List<com.xyzstore.immortal_airlines.model.Seat> seats = flightService.getSeatsForFlight(flightId);
        return ResponseEntity.ok(seats);
    }

}