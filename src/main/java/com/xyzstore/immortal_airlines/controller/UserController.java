package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.BookingResponse;
import com.xyzstore.immortal_airlines.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final BookingService bookingService;

    @Autowired
    public UserController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard/upcoming-flights")
    public ResponseEntity<List<BookingResponse>> getUpcomingFlights(@AuthenticationPrincipal UserDetails userDetails) {
        List<BookingResponse> reservations = bookingService.getUserReservations(userDetails.getUsername());
        List<BookingResponse> upcomingReservations = reservations.stream()
                .filter(r -> r.getBookingTime().isAfter(LocalDateTime.now().minusDays(1)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(upcomingReservations);
    }

    @GetMapping("/dashboard/flight-history")
    public ResponseEntity<List<BookingResponse>> getFlightHistory(@AuthenticationPrincipal UserDetails userDetails) {
        List<BookingResponse> reservations = bookingService.getUserReservations(userDetails.getUsername());
        List<BookingResponse> pastReservations = reservations.stream()
                .filter(r -> r.getBookingTime().isBefore(LocalDateTime.now().minusDays(1)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(pastReservations);
    }
}
