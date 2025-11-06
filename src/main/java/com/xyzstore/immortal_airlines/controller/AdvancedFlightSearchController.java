package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.AdvancedFlightSearchRequest;
import com.xyzstore.immortal_airlines.dto.AdvancedFlightSearchResponse;
import com.xyzstore.immortal_airlines.service.AdvancedFlightSearchService;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/flights")
public class AdvancedFlightSearchController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdvancedFlightSearchController.class);
    
    private final AdvancedFlightSearchService advancedFlightSearchService;
    private final InputSanitizationService inputSanitizationService;
    
    @Autowired
    public AdvancedFlightSearchController(AdvancedFlightSearchService advancedFlightSearchService,
                                        InputSanitizationService inputSanitizationService) {
        this.advancedFlightSearchService = advancedFlightSearchService;
        this.inputSanitizationService = inputSanitizationService;
    }
    
    @PostMapping("/search/advanced")
    public ResponseEntity<Page<AdvancedFlightSearchResponse>> searchFlights(@Valid @RequestBody AdvancedFlightSearchRequest request) {
        logger.info("Advanced flight search request: {}", request);
        
        try {
            // Sanitize input
            sanitizeSearchRequest(request);
            
            // Perform advanced search
            Page<AdvancedFlightSearchResponse> results = advancedFlightSearchService.searchFlights(request);
            
            logger.info("Advanced flight search completed. Found {} results", results.getTotalElements());
            return ResponseEntity.ok(results);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid search parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error during advanced flight search", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/search/suggestions")
    public ResponseEntity<?> getSearchSuggestions(@RequestParam String query) {
        logger.info("Search suggestions request for query: {}", query);
        
        try {
            // Sanitize query
            String sanitizedQuery = inputSanitizationService.sanitizeText(query);
            
            // For now, return empty suggestions - this would be enhanced with actual airport/airline data
            return ResponseEntity.ok().body("[]");
            
        } catch (Exception e) {
            logger.error("Error getting search suggestions", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/carbon-emissions/{flightId}")
    public ResponseEntity<?> getFlightCarbonEmissions(@PathVariable Long flightId) {
        logger.info("Carbon emissions request for flight: {}", flightId);
        
        try {
            // This would integrate with the carbon emission service
            // For now, return a placeholder response
            return ResponseEntity.ok().body("{\"emissions\": 150.50, \"category\": \"Medium\", \"offsetCost\": 2.26}");
            
        } catch (Exception e) {
            logger.error("Error getting carbon emissions", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/price-history/{flightId}")
    public ResponseEntity<?> getFlightPriceHistory(@PathVariable Long flightId) {
        logger.info("Price history request for flight: {}", flightId);
        
        try {
            // This would integrate with pricing service for historical data
            // For now, return a placeholder response
            return ResponseEntity.ok().body("{\"current\": 299.99, \"low\": 239.99, \"typical\": 299.99, \"high\": 359.99}");
            
        } catch (Exception e) {
            logger.error("Error getting price history", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private void sanitizeSearchRequest(AdvancedFlightSearchRequest request) {
        // Sanitize string inputs
        if (request.getDepartureId() != null) {
            request.setDepartureId(inputSanitizationService.sanitizeAirportCode(request.getDepartureId()));
        }
        if (request.getArrivalId() != null) {
            request.setArrivalId(inputSanitizationService.sanitizeAirportCode(request.getArrivalId()));
        }
        if (request.getAirline() != null) {
            request.setAirline(inputSanitizationService.sanitizeText(request.getAirline()));
        }
        
        // Validate dates
        if (request.getOutboundDate() == null) {
            throw new IllegalArgumentException("Outbound date is required");
        }
        
        // Validate pagination
        if (request.getPage() < 0) {
            request.setPage(0);
        }
        if (request.getSize() <= 0 || request.getSize() > 100) {
            request.setSize(20);
        }
        
        // Validate price range
        if (request.getMinPrice() != null && request.getMaxPrice() != null) {
            if (request.getMinPrice().compareTo(request.getMaxPrice()) > 0) {
                throw new IllegalArgumentException("Minimum price cannot be greater than maximum price");
            }
        }
        
        // Validate duration range
        if (request.getMinDuration() != null && request.getMaxDuration() != null) {
            if (request.getMinDuration() > request.getMaxDuration()) {
                throw new IllegalArgumentException("Minimum duration cannot be greater than maximum duration");
            }
        }
    }
}