package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.BookingRequest;
import com.xyzstore.immortal_airlines.dto.BookingResponse;
import com.xyzstore.immortal_airlines.service.BookingService;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final BookingService bookingService;
    private final InputSanitizationService sanitizationService;

    @Autowired
    public ReservationController(BookingService bookingService, InputSanitizationService sanitizationService) {
        this.bookingService = bookingService;
        this.sanitizationService = sanitizationService;
    }

    @PostMapping("/book")
    public ResponseEntity<BookingResponse> bookFlight(@Valid @RequestBody BookingRequest bookingRequest, @AuthenticationPrincipal UserDetails userDetails) {
        // Sanitize input (though BookingRequest only has seatId which is a Long)
        // Additional validation is handled by @Valid annotation
        BookingResponse bookingResponse = bookingService.bookFlight(bookingRequest, userDetails.getUsername());
        return ResponseEntity.ok(bookingResponse);
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<BookingResponse> cancelReservation(@PathVariable Long reservationId, @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse cancelledReservation = bookingService.cancelReservation(reservationId, userDetails.getUsername());
        return ResponseEntity.ok(cancelledReservation);
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<List<BookingResponse>> getUserReservations(@AuthenticationPrincipal UserDetails userDetails) {
        List<BookingResponse> reservations = bookingService.getUserReservations(userDetails.getUsername());
        return ResponseEntity.ok(reservations);
    }
}
