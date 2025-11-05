package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.dto.BookingRequest;
import com.xyzstore.immortal_airlines.dto.BookingResponse;
import com.xyzstore.immortal_airlines.exception.BookingException;
import com.xyzstore.immortal_airlines.exception.SeatNotAvailableException;
import com.xyzstore.immortal_airlines.model.*;
import com.xyzstore.immortal_airlines.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final SeatRepository seatRepository;
    private final FlightRepository flightRepository;
    private final PricingService pricingService;
    private final RefundRepository refundRepository;

    @Autowired
    public BookingService(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            SeatRepository seatRepository,
            FlightRepository flightRepository,
            PricingService pricingService,
            RefundRepository refundRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.seatRepository = seatRepository;
        this.flightRepository = flightRepository;
        this.pricingService = pricingService;
        this.refundRepository = refundRepository;
    }

    @Transactional
    public BookingResponse bookFlight(BookingRequest request, String userEmail) {
        logger.info("Attempting to book flight for user: {} with seat ID: {}", userEmail, request.getSeatId());
        
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Authenticated user not found."));

        // Use pessimistic locking to prevent race conditions
        Seat seat = seatRepository.findByIdWithLock(request.getSeatId())
                .orElseThrow(() -> new EntityNotFoundException("Seat not found with ID: " + request.getSeatId()));

        if (seat.isBooked()) {
            logger.warn("Seat {} is already booked", seat.getSeatNumber());
            throw new SeatNotAvailableException("Seat " + seat.getSeatNumber() + " is already booked.");
        }

        Flight flight = seat.getFlight();
        if (flight.getAvailableSeats() <= 0) {
            logger.warn("Flight {} is fully booked", flight.getFlightNumber());
            throw new BookingException("Flight " + flight.getFlightNumber() + " is fully booked.");
        }

        // Mark seat as booked and decrement available seats on the flight
        seat.setBooked(true);
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);

        BigDecimal price = pricingService.calculatePrice(flight.getBasePrice(), seat.getSeatClass());

        Reservation reservation = new Reservation(user, seat, price);

        seatRepository.save(seat);
        flightRepository.save(flight);
        Reservation savedReservation = reservationRepository.save(reservation);
        
        logger.info("Successfully booked reservation ID: {} for user: {}", savedReservation.getId(), userEmail);
        
        return convertToBookingResponse(savedReservation);
    }

    @Transactional
    public BookingResponse cancelReservation(Long reservationId, String userEmail) {
        logger.info("Attempting to cancel reservation ID: {} for user: {}", reservationId, userEmail);
        
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with ID: " + reservationId));

        if (!reservation.getUser().getEmail().equals(userEmail)) {
            logger.warn("User {} attempted to cancel reservation {} without authorization", userEmail, reservationId);
            throw new BookingException("You are not authorized to cancel this reservation.");
        }

        if (reservation.getReservationStatus() == ReservationStatus.CANCELLED) {
            logger.warn("Reservation {} is already cancelled", reservationId);
            throw new BookingException("This reservation is already cancelled.");
        }

        BigDecimal refundAmount = calculateRefundAmount(reservation);
        
        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            Refund refund = new Refund(reservation, refundAmount);
            refundRepository.save(refund);
            logger.info("Refund of {} processed for reservation {}", refundAmount, reservationId);
        }

        reservation.setReservationStatus(ReservationStatus.CANCELLED);

        Seat seat = reservation.getSeat();
        seat.setBooked(false);
        seatRepository.save(seat);

        Flight flight = seat.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);

        Reservation cancelledReservation = reservationRepository.save(reservation);
        logger.info("Successfully cancelled reservation ID: {} for user: {}", reservationId, userEmail);
        
        return convertToBookingResponse(cancelledReservation);
    }

    public List<BookingResponse> getUserReservations(String userEmail) {
        logger.info("Fetching reservations for user: {}", userEmail);
        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("Authenticated user not found."));
        List<Reservation> reservations = reservationRepository.findByUserId(user.getId());
        return reservations.stream()
                .map(this::convertToBookingResponse)
                .collect(Collectors.toList());
    }

    private BigDecimal calculateRefundAmount(Reservation reservation) {
        // Check if cancellation is within 24 hours of booking
        if (reservation.getBookingTime().isAfter(LocalDateTime.now().minusHours(24))) {
            logger.debug("Full refund for reservation {} - within 24 hours of booking", reservation.getId());
            return reservation.getTotalPrice(); // Full refund
        } else {
            logger.debug("Partial refund for reservation {} - outside 24 hours of booking", reservation.getId());
            return reservation.getTotalPrice().multiply(BigDecimal.valueOf(0.5)); // 50% refund
        }
    }

    private BookingResponse convertToBookingResponse(Reservation reservation) {
        BookingResponse response = new BookingResponse();
        response.setId(reservation.getId());
        response.setUserEmail(reservation.getUser().getEmail());
        response.setFlightNumber(reservation.getSeat().getFlight().getFlightNumber());
        response.setSeatNumber(reservation.getSeat().getSeatNumber());
        response.setSeatClass(reservation.getSeat().getSeatClass().name());
        response.setTotalPrice(reservation.getTotalPrice());
        response.setBookingTime(reservation.getBookingTime());
        response.setStatus(reservation.getReservationStatus());
        return response;
    }

    public List<Reservation> getBookingsForFlight(Long flightId) {
        return reservationRepository.findBySeatFlightId(flightId);
    }
}