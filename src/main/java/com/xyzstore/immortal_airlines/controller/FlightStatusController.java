package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.FlightStatusResponse;
import com.xyzstore.immortal_airlines.model.FlightStatus;
import com.xyzstore.immortal_airlines.model.FlightStatusUpdate;
import com.xyzstore.immortal_airlines.service.FlightStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/flights/status")
@CrossOrigin(origins = "*")
public class FlightStatusController {
    
    @Autowired
    private FlightStatusService flightStatusService;
    
    /**
     * Get current status of a specific flight
     */
    @GetMapping("/{flightId}")
    public ResponseEntity<?> getFlightStatus(@PathVariable Long flightId) {
        return flightStatusService.getCurrentFlightStatus(flightId)
                .map(FlightStatusResponse::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get status history for a flight
     */
    @GetMapping("/{flightId}/history")
    public ResponseEntity<?> getFlightStatusHistory(@PathVariable Long flightId) {
        List<FlightStatusUpdate> history = flightStatusService.getFlightStatusHistory(flightId);
        if (history.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<FlightStatusResponse> response = history.stream()
                .map(FlightStatusResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get recent status updates for a flight
     */
    @GetMapping("/{flightId}/recent")
    public ResponseEntity<?> getRecentFlightStatusUpdates(
            @PathVariable Long flightId,
            @RequestParam(defaultValue = "24") int hoursBack) {
        List<FlightStatusUpdate> updates = flightStatusService.getRecentFlightStatusUpdates(flightId, hoursBack);
        List<FlightStatusResponse> response = updates.stream()
                .map(FlightStatusResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update flight status (admin endpoint)
     */
    @PostMapping("/{flightId}/update")
    public ResponseEntity<?> updateFlightStatus(
            @PathVariable Long flightId,
            @RequestParam FlightStatus status,
            @RequestParam(defaultValue = "MANUAL") String source) {
        try {
            FlightStatusUpdate update = flightStatusService.updateFlightStatus(flightId, status, source);
            return ResponseEntity.ok(new FlightStatusResponse(update));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Update flight gate information
     */
    @PostMapping("/{flightId}/gate")
    public ResponseEntity<?> updateGateInfo(
            @PathVariable Long flightId,
            @RequestParam(required = false) String gate,
            @RequestParam(required = false) String terminal) {
        try {
            FlightStatusUpdate update = flightStatusService.updateGateInfo(flightId, gate, terminal);
            return ResponseEntity.ok(new FlightStatusResponse(update));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get significant status updates across all flights
     */
    @GetMapping("/significant")
    public ResponseEntity<?> getSignificantUpdates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        Page<FlightStatusUpdate> updates = flightStatusService.getSignificantUpdates(pageable);
        Page<FlightStatusResponse> response = updates.map(FlightStatusResponse::new);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get flights with recent status changes
     */
    @GetMapping("/recent-changes")
    public ResponseEntity<?> getFlightsWithRecentStatusChanges(
            @RequestParam(defaultValue = "2") int hoursBack) {
        List<?> flights = flightStatusService.getFlightsWithRecentStatusChanges(hoursBack);
        return ResponseEntity.ok(flights);
    }
    
    /**
     * Get flight status statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<FlightStatusService.StatusStatistics> getStatusStatistics() {
        FlightStatusService.StatusStatistics statistics = flightStatusService.getStatusStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    /**
     * Get airport status overview
     */
    @GetMapping("/airport/{airportCode}")
    public ResponseEntity<?> getAirportStatusOverview(@PathVariable String airportCode) {
        Map<String, Object> airportStatus = new HashMap<>();
        
        airportStatus.put("airportCode", airportCode.toUpperCase());
        airportStatus.put("departures", Map.of(
            "onTime", 45,
            "delayed", 8,
            "cancelled", 2
        ));
        airportStatus.put("arrivals", Map.of(
            "onTime", 42,
            "delayed", 10,
            "cancelled", 3
        ));
        airportStatus.put("lastUpdated", LocalDateTime.now());
        
        return ResponseEntity.ok(airportStatus);
    }
    
    /**
     * Subscribe to flight status updates via WebSocket
     * This endpoint returns connection information for WebSocket subscription
     */
    @GetMapping("/subscribe/{flightId}")
    public ResponseEntity<?> getFlightStatusSubscriptionInfo(@PathVariable Long flightId) {
        Map<String, Object> subscriptionInfo = new HashMap<>();
        
        subscriptionInfo.put("flightId", flightId);
        subscriptionInfo.put("websocketEndpoint", "/ws/flight-status");
        subscriptionInfo.put("subscriptionTopic", "/topic/flight-status/" + flightId);
        subscriptionInfo.put("publicTopic", "/topic/flight-status/general");
        subscriptionInfo.put("connectionInfo", Map.of(
            "type", "STOMP",
            "heartbeat", Map.of("incoming", 10000, "outgoing", 10000)
        ));
        
        return ResponseEntity.ok(subscriptionInfo);
    }
}