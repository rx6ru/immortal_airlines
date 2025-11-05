package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.UpdateFlightStatusRequest;
import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.model.Reservation;
import com.xyzstore.immortal_airlines.service.BookingService;
import com.xyzstore.immortal_airlines.service.FlightService;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final FlightService flightService;
    private final BookingService bookingService;
    private final InputSanitizationService sanitizationService;

    @Autowired
    public AdminController(FlightService flightService, BookingService bookingService, InputSanitizationService sanitizationService) {
        this.flightService = flightService;
        this.bookingService = bookingService;
        this.sanitizationService = sanitizationService;
    }

    @PostMapping("/flights")
    public ResponseEntity<Flight> addFlight(@RequestBody Flight flight) {
        Flight savedFlight = flightService.saveFlight(flight);
        return new ResponseEntity<>(savedFlight, HttpStatus.CREATED);
    }

    @PutMapping("/flights/{flightId}/status")
    public ResponseEntity<Flight> updateFlightStatus(@PathVariable Long flightId, @Valid @RequestBody UpdateFlightStatusRequest request) {
        // Sanitize input (UpdateFlightStatusRequest only has status which is an enum)
        // Additional validation is handled by @Valid annotation
        Flight updatedFlight = flightService.updateFlightStatus(flightId, request.getStatus());
        return ResponseEntity.ok(updatedFlight);
    }

    @GetMapping("/flights/{flightId}/bookings")
    public ResponseEntity<List<Reservation>> getFlightBookings(@PathVariable Long flightId) {
        List<Reservation> bookings = bookingService.getBookingsForFlight(flightId);
        return ResponseEntity.ok(bookings);
    }
}
