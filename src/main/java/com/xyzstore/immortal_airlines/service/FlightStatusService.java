package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.model.FlightStatus;
import com.xyzstore.immortal_airlines.model.FlightStatusUpdate;
import com.xyzstore.immortal_airlines.repository.FlightRepository;
import com.xyzstore.immortal_airlines.repository.FlightStatusUpdateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class FlightStatusService {
    
    @Autowired
    private FlightStatusUpdateRepository statusUpdateRepository;
    
    @Autowired
    private FlightRepository flightRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    private final Random random = new Random();
    
    /**
     * Status statistics data class
     */
    public static class StatusStatistics {
        private Long onTimeCount;
        private Long delayedCount;
        private Long cancelledCount;
        private Long boardingCount;
        private Long departedCount;
        private Long totalCount;
        
        public StatusStatistics() {}
        
        public StatusStatistics(Long onTimeCount, Long delayedCount, Long cancelledCount, 
                              Long boardingCount, Long departedCount, Long totalCount) {
            this.onTimeCount = onTimeCount;
            this.delayedCount = delayedCount;
            this.cancelledCount = cancelledCount;
            this.boardingCount = boardingCount;
            this.departedCount = departedCount;
            this.totalCount = totalCount;
        }
        
        public Long getOnTimeCount() { return onTimeCount; }
        public void setOnTimeCount(Long onTimeCount) { this.onTimeCount = onTimeCount; }
        
        public Long getDelayedCount() { return delayedCount; }
        public void setDelayedCount(Long delayedCount) { this.delayedCount = delayedCount; }
        
        public Long getCancelledCount() { return cancelledCount; }
        public void setCancelledCount(Long cancelledCount) { this.cancelledCount = cancelledCount; }
        
        public Long getBoardingCount() { return boardingCount; }
        public void setBoardingCount(Long boardingCount) { this.boardingCount = boardingCount; }
        
        public Long getDepartedCount() { return departedCount; }
        public void setDepartedCount(Long departedCount) { this.departedCount = departedCount; }
        
        public Long getTotalCount() { return totalCount; }
        public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
    }
    
    /**
     * Get the current status of a flight
     */
    public Optional<FlightStatusUpdate> getCurrentFlightStatus(Long flightId) {
        return flightRepository.findById(flightId)
                .flatMap(statusUpdateRepository::findTopByFlightOrderByUpdatedAtDesc);
    }
    
    /**
     * Get all status updates for a flight
     */
    public List<FlightStatusUpdate> getFlightStatusHistory(Long flightId) {
        return flightRepository.findById(flightId)
                .map(statusUpdateRepository::findByFlightOrderByUpdatedAtDesc)
                .orElse(List.of());
    }
    
    /**
     * Get recent status updates for a flight
     */
    public List<FlightStatusUpdate> getRecentFlightStatusUpdates(Long flightId, int hoursBack) {
        LocalDateTime since = LocalDateTime.now().minusHours(hoursBack);
        return statusUpdateRepository.findUpdatesByFlightIdSince(flightId, since);
    }
    
    /**
     * Update flight status
     */
    @Transactional
    public FlightStatusUpdate updateFlightStatus(Long flightId, FlightStatus newStatus, String source) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        FlightStatusUpdate update = new FlightStatusUpdate();
        update.setFlight(flight);
        update.setStatus(newStatus);
        update.setUpdatedAt(LocalDateTime.now());
        update.setSource(source);
        
        // Calculate delay if applicable
        if (newStatus == FlightStatus.DELAYED) {
            calculateDelay(update);
        }
        
        // Determine if this is a significant update
        update.setIsSignificant(isSignificantUpdate(flight, newStatus));
        
        FlightStatusUpdate savedUpdate = statusUpdateRepository.save(update);
        
        // Send real-time notification
        sendStatusUpdateNotification(savedUpdate);
        
        return savedUpdate;
    }
    
    /**
     * Update flight gate information
     */
    @Transactional
    public FlightStatusUpdate updateGateInfo(Long flightId, String gate, String terminal) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        
        FlightStatusUpdate update = new FlightStatusUpdate();
        update.setFlight(flight);
        update.setStatus(getCurrentStatus(flight));
        update.setGate(gate);
        update.setTerminal(terminal);
        update.setUpdatedAt(LocalDateTime.now());
        update.setSource("AIRPORT");
        update.setIsSignificant(true); // Gate changes are always significant
        
        FlightStatusUpdate savedUpdate = statusUpdateRepository.save(update);
        sendStatusUpdateNotification(savedUpdate);
        
        return savedUpdate;
    }
    
    /**
     * Get significant status updates across all flights
     */
    public Page<FlightStatusUpdate> getSignificantUpdates(Pageable pageable) {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        return statusUpdateRepository.findSignificantUpdatesSince(since, pageable);
    }
    
    /**
     * Get flights with recent status changes
     */
    public List<Flight> getFlightsWithRecentStatusChanges(int hoursBack) {
        LocalDateTime since = LocalDateTime.now().minusHours(hoursBack);
        return statusUpdateRepository.findUpdatesForFlightsDepartingBetween(since, LocalDateTime.now().plusDays(1))
                .stream()
                .map(FlightStatusUpdate::getFlight)
                .distinct()
                .toList();
    }
    
    /**
     * Get flight status statistics
     */
    public StatusStatistics getStatusStatistics() {
        Long onTimeCount = statusUpdateRepository.countByStatus(FlightStatus.ON_TIME);
        Long delayedCount = statusUpdateRepository.countByStatus(FlightStatus.DELAYED);
        Long cancelledCount = statusUpdateRepository.countByStatus(FlightStatus.CANCELLED);
        Long boardingCount = statusUpdateRepository.countByStatus(FlightStatus.BOARDING);
        Long departedCount = statusUpdateRepository.countByStatus(FlightStatus.DEPARTED);
        
        Long totalCount = onTimeCount + delayedCount + cancelledCount + boardingCount + departedCount;
        
        return new StatusStatistics(onTimeCount, delayedCount, cancelledCount, 
                                  boardingCount, departedCount, totalCount);
    }
    
    /**
     * Simulate real-time flight status updates
     */
    @Scheduled(fixedDelay = 30000) // Run every 30 seconds
    public void simulateRealTimeUpdates() {
        // Get flights departing in the next 6 hours or that departed in the last 2 hours
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departureWindowStart = now.minusHours(2);
        LocalDateTime departureWindowEnd = now.plusHours(6);
        
        List<Flight> activeFlights = flightRepository.findAll().stream()
                .filter(flight -> flight.getDepartureTime().isAfter(departureWindowStart) && 
                                flight.getDepartureTime().isBefore(departureWindowEnd))
                .toList();
        
        for (Flight flight : activeFlights) {
            // Random chance to update status (10% chance)
            if (random.nextInt(100) < 10) {
                simulateFlightStatusChange(flight);
            }
        }
    }
    
    private void simulateFlightStatusChange(Flight flight) {
        FlightStatus currentStatus = getCurrentStatus(flight);
        FlightStatus newStatus = generateNextStatus(currentStatus, flight);
        
        if (newStatus != currentStatus) {
            updateFlightStatus(flight.getId(), newStatus, "SIMULATION");
        }
    }
    
    private FlightStatus generateNextStatus(FlightStatus currentStatus, Flight flight) {
        LocalDateTime now = LocalDateTime.now();
        long minutesUntilDeparture = ChronoUnit.MINUTES.between(now, flight.getDepartureTime());
        long minutesSinceDeparture = ChronoUnit.MINUTES.between(flight.getDepartureTime(), now);
        
        return switch (currentStatus) {
            case SCHEDULED, ON_TIME -> {
                if (minutesUntilDeparture <= 30 && minutesUntilDeparture > 0) {
                    yield FlightStatus.BOARDING;
                } else if (minutesUntilDeparture <= 0 && minutesSinceDeparture <= 30) {
                    yield FlightStatus.DEPARTED;
                } else if (random.nextInt(100) < 5) { // 5% chance of delay
                    yield FlightStatus.DELAYED;
                } else {
                    yield currentStatus;
                }
            }
            case BOARDING -> {
                if (minutesUntilDeparture <= 0) {
                    yield FlightStatus.DEPARTED;
                } else {
                    yield currentStatus;
                }
            }
            case DEPARTED -> {
                if (minutesSinceDeparture > 30) {
                    yield FlightStatus.IN_FLIGHT;
                } else {
                    yield currentStatus;
                }
            }
            case IN_FLIGHT -> {
                if (minutesSinceDeparture > 120) { // Assume 2+ hour flights
                    yield FlightStatus.ARRIVED;
                } else {
                    yield currentStatus;
                }
            }
            case DELAYED -> {
                if (random.nextInt(100) < 70) { // 70% chance of becoming on time
                    yield FlightStatus.ON_TIME;
                } else {
                    yield currentStatus;
                }
            }
            default -> currentStatus;
        };
    }
    
    private FlightStatus getCurrentStatus(Flight flight) {
        return statusUpdateRepository.findTopByFlightOrderByUpdatedAtDesc(flight)
                .map(FlightStatusUpdate::getStatus)
                .orElse(FlightStatus.SCHEDULED);
    }
    
    private void calculateDelay(FlightStatusUpdate update) {
        Flight flight = update.getFlight();
        int delayMinutes = 15 + random.nextInt(120); // 15-135 minutes delay
        update.setDelayMinutes(delayMinutes);
        
        LocalDateTime newEstimatedDeparture = flight.getDepartureTime().plusMinutes(delayMinutes);
        update.setEstimatedDepartureTime(newEstimatedDeparture);
        
        // Update estimated arrival time (assuming same delay)
        LocalDateTime newEstimatedArrival = flight.getArrivalTime().plusMinutes(delayMinutes);
        update.setEstimatedArrivalTime(newEstimatedArrival);
        
        String[] delayReasons = {
            "Weather conditions",
            "Air traffic control delays",
            "Aircraft maintenance",
            "Crew scheduling",
            "Security check",
            "Late arrival of connecting flight"
        };
        update.setDelayReason(delayReasons[random.nextInt(delayReasons.length)]);
    }
    
    private boolean isSignificantUpdate(Flight flight, FlightStatus newStatus) {
        FlightStatus currentStatus = getCurrentStatus(flight);
        
        // Status changes are significant
        if (currentStatus != newStatus) {
            return true;
        }
        
        // Certain statuses are always significant
        return newStatus == FlightStatus.CANCELLED || 
               newStatus == FlightStatus.DELAYED ||
               newStatus == FlightStatus.DIVERTED;
    }
    
    private void sendStatusUpdateNotification(FlightStatusUpdate update) {
        try {
            messagingTemplate.convertAndSend("/topic/flight-status/" + update.getFlight().getId(), update);
            messagingTemplate.convertAndSend("/topic/flight-status/general", update);
        } catch (Exception e) {
            // Log error but don't fail the update
            System.err.println("Failed to send WebSocket notification: " + e.getMessage());
        }
    }
}