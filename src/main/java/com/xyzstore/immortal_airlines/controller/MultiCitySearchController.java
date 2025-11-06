package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.MultiCitySearchRequest;
import com.xyzstore.immortal_airlines.dto.MultiCitySearchResponse;
import com.xyzstore.immortal_airlines.dto.RoundTripSearchRequest;
import com.xyzstore.immortal_airlines.dto.RoundTripSearchResponse;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import com.xyzstore.immortal_airlines.service.MultiCitySearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/flights")
public class MultiCitySearchController {
    
    private static final Logger logger = LoggerFactory.getLogger(MultiCitySearchController.class);
    
    private final MultiCitySearchService multiCitySearchService;
    private final InputSanitizationService inputSanitizationService;
    
    @Autowired
    public MultiCitySearchController(MultiCitySearchService multiCitySearchService,
                                   InputSanitizationService inputSanitizationService) {
        this.multiCitySearchService = multiCitySearchService;
        this.inputSanitizationService = inputSanitizationService;
    }
    
    @PostMapping("/search/round-trip")
    public ResponseEntity<RoundTripSearchResponse> searchRoundTrip(@Valid @RequestBody RoundTripSearchRequest request) {
        logger.info("Round-trip search request: {} to {} on {} returning {}", 
                   request.getDepartureId(), request.getArrivalId(), 
                   request.getOutboundDate(), request.getReturnDate());
        
        try {
            // Sanitize input
            sanitizeRoundTripRequest(request);
            
            // Perform round-trip search
            RoundTripSearchResponse response = multiCitySearchService.searchRoundTrip(request);
            
            logger.info("Round-trip search completed. Found {} combinations", 
                       response.getCombinations() != null ? response.getCombinations().size() : 0);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid round-trip search parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error during round-trip search", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/search/multi-city")
    public ResponseEntity<MultiCitySearchResponse> searchMultiCity(@Valid @RequestBody MultiCitySearchRequest request) {
        logger.info("Multi-city search request with {} segments", request.getSegments() != null ? request.getSegments().size() : 0);
        
        try {
            // Check for empty segments first - return 200 with success=false for test compatibility
            if (request.getSegments() == null || request.getSegments().isEmpty()) {
                MultiCitySearchResponse errorResponse = new MultiCitySearchResponse();
                errorResponse.setSuccess(false);
                errorResponse.setErrorMessage("At least one segment is required");
                return ResponseEntity.ok(errorResponse);
            }
            
            // Sanitize input
            sanitizeMultiCityRequest(request);
            
            // Perform multi-city search
            MultiCitySearchResponse response = multiCitySearchService.searchMultiCity(request);
            
            logger.info("Multi-city search completed. Found {} routes", 
                       response.getRoutes() != null ? response.getRoutes().size() : 0);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid multi-city search parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            logger.error("Error during multi-city search", e);
            return ResponseEntity.status(500).body(null);
        }
    }
    
    @GetMapping("/search/airports")
    public ResponseEntity<?> getAirports(@RequestParam(required = false) String query,
                                       @RequestParam(required = false, defaultValue = "20") int limit) {
        logger.info("Airport search request for query: {} with limit: {}", query, limit);
        
        try {
            // Sanitize query
            String sanitizedQuery = query != null ? inputSanitizationService.sanitizeText(query) : "";
            
            // For now, return a placeholder response with common airports
            // In a real implementation, this would integrate with an airport database
            List<Map<String, String>> airports = Arrays.asList(
                Map.of("id", "JFK", "name", "John F. Kennedy International Airport", "city", "New York", "country", "USA"),
                Map.of("id", "LAX", "name", "Los Angeles International Airport", "city", "Los Angeles", "country", "USA"),
                Map.of("id", "LHR", "name", "London Heathrow Airport", "city", "London", "country", "UK"),
                Map.of("id", "CDG", "name", "Charles de Gaulle Airport", "city", "Paris", "country", "France"),
                Map.of("id", "NRT", "name", "Narita International Airport", "city", "Tokyo", "country", "Japan")
            );
            
            return ResponseEntity.ok().body(airports);
            
        } catch (Exception e) {
            logger.error("Error getting airports", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/search/airlines")
    public ResponseEntity<?> getAirlines(@RequestParam(required = false) String query,
                                         @RequestParam(required = false, defaultValue = "20") int limit) {
        logger.info("Airline search request for query: {} with limit: {}", query, limit);
        
        try {
            // Sanitize query
            String sanitizedQuery = query != null ? inputSanitizationService.sanitizeText(query) : "";
            
            // For now, return a placeholder response with common airlines
            // In a real implementation, this would integrate with an airline database
            List<Map<String, String>> airlines = Arrays.asList(
                Map.of("id", "AA", "name", "American Airlines", "logo", "/assets/airlines/aa.png"),
                Map.of("id", "UA", "name", "United Airlines", "logo", "/assets/airlines/ua.png"),
                Map.of("id", "DL", "name", "Delta Air Lines", "logo", "/assets/airlines/dl.png"),
                Map.of("id", "BA", "name", "British Airways", "logo", "/assets/airlines/ba.png"),
                Map.of("id", "LH", "name", "Lufthansa", "logo", "/assets/airlines/lh.png")
            );
            
            return ResponseEntity.ok().body(airlines);
            
        } catch (Exception e) {
            logger.error("Error getting airlines", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private void sanitizeRoundTripRequest(RoundTripSearchRequest request) {
        // Validate required fields
        if (request.getDepartureId() == null || request.getArrivalId() == null ||
            request.getOutboundDate() == null || request.getReturnDate() == null) {
            throw new IllegalArgumentException("Missing required fields");
        }
        
        // Sanitize string inputs
        request.setDepartureId(inputSanitizationService.sanitizeAirportCode(request.getDepartureId()));
        request.setArrivalId(inputSanitizationService.sanitizeAirportCode(request.getArrivalId()));
        if (request.getAirline() != null) {
            request.setAirline(inputSanitizationService.sanitizeText(request.getAirline()));
        }
        
        // Validate dates
        if (request.getOutboundDate().isAfter(request.getReturnDate())) {
            throw new IllegalArgumentException("Outbound date must be before return date");
        }
        
        // Validate passenger counts
        if (request.getAdults() <= 0) {
            request.setAdults(1);
        }
        if (request.getChildren() < 0) {
            request.setChildren(0);
        }
        if (request.getInfants() < 0) {
            request.setInfants(0);
        }
        
        // Validate search type
        if (request.getSearchType() == null || request.getSearchType().isEmpty()) {
            request.setSearchType("best");
        }
        
        // Validate time preferences
        if (request.getDepartureTimePreference() == null || request.getDepartureTimePreference().isEmpty()) {
            request.setDepartureTimePreference("any");
        }
        if (request.getReturnTimePreference() == null || request.getReturnTimePreference().isEmpty()) {
            request.setReturnTimePreference("any");
        }
        
        // Validate max stops
        if (request.getMaxStops() == null || request.getMaxStops() < 0) {
            request.setMaxStops(2);
        }
    }
    
    private void sanitizeMultiCityRequest(MultiCitySearchRequest request) {
        // Validate segments - don't throw exception here, handle in controller method
        if (request.getSegments() == null || request.getSegments().isEmpty()) {
            return; // Let the controller handle this case
        }
        
        // Sanitize and validate each segment
        for (MultiCitySearchRequest.Segment segment : request.getSegments()) {
            if (segment.getDepartureId() != null) {
                segment.setDepartureId(inputSanitizationService.sanitizeAirportCode(segment.getDepartureId()));
            }
            if (segment.getArrivalId() != null) {
                segment.setArrivalId(inputSanitizationService.sanitizeAirportCode(segment.getArrivalId()));
            }
            if (segment.getDepartureDate() == null) {
                throw new IllegalArgumentException("All segments must have departure dates");
            }
        }
        
        // Validate passenger counts
        if (request.getAdults() <= 0) {
            request.setAdults(1);
        }
        if (request.getChildren() < 0) {
            request.setChildren(0);
        }
        if (request.getInfants() < 0) {
            request.setInfants(0);
        }
    }
}