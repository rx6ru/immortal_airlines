package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.dto.AdvancedFlightSearchRequest;
import com.xyzstore.immortal_airlines.dto.AdvancedFlightSearchResponse;
import com.xyzstore.immortal_airlines.dto.SearchType;
import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdvancedFlightSearchService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdvancedFlightSearchService.class);
    
    private final FlightRepository flightRepository;
    private final CarbonEmissionService carbonEmissionService;
    private final FlightPricingService flightPricingService;
    
    @Autowired
    public AdvancedFlightSearchService(FlightRepository flightRepository, 
                                       CarbonEmissionService carbonEmissionService,
                                       FlightPricingService flightPricingService) {
        this.flightRepository = flightRepository;
        this.carbonEmissionService = carbonEmissionService;
        this.flightPricingService = flightPricingService;
    }
    
    public Page<AdvancedFlightSearchResponse> searchFlights(AdvancedFlightSearchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Search request cannot be null");
        }

        if (request.getOutboundDate() == null) {
            throw new IllegalArgumentException("Outbound date cannot be null");
        }

        logger.info("Advanced flight search: {} to {} on {} with filters", 
                   request.getDepartureId(), request.getArrivalId(), request.getOutboundDate());
        
        // Build pageable with dynamic sorting based on search type
        Pageable pageable = buildPageable(request);

        // Get ALL base flights from repository that match origin, destination, and date
        LocalDateTime startOfDay = request.getOutboundDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        
        List<Flight> allFlights = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
            request.getDepartureId(), request.getArrivalId(), startOfDay, endOfDay);

        // Apply advanced filtering to the full list
        List<Flight> filteredFlights = allFlights.stream()
            .filter(flight -> applyAdvancedFilters(flight, request))
            .collect(Collectors.toList());

        // Convert to response format
        List<AdvancedFlightSearchResponse> responses = filteredFlights.stream()
            .map(flight -> convertToResponse(flight, request))
            .collect(Collectors.toList());
        
        // Apply search type ranking
        responses = rankFlights(responses, request.getSearchType());

        // Manually paginate the results
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());
        List<AdvancedFlightSearchResponse> pageContent = new ArrayList<>();
        if (start <= end) {
            pageContent = responses.subList(start, end);
        }

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, responses.size());
    }
    
    private Pageable buildPageable(AdvancedFlightSearchRequest request) {
        Sort sort = determineSort(request.getSearchType());
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }
    
    private Sort determineSort(SearchType searchType) {
        switch (searchType) {
            case CHEAP:
                return Sort.by(Sort.Direction.ASC, "basePrice");
            case FAST:
                return Sort.by(Sort.Direction.ASC, "flightDuration");
            case BEST:
            default:
                // Best: combination of price, duration, and convenience
                return Sort.by(Sort.Direction.ASC, "basePrice")
                          .and(Sort.by(Sort.Direction.ASC, "flightDuration"))
                          .and(Sort.by(Sort.Direction.ASC, "stops"));
        }
    }
    
    private boolean applyAdvancedFilters(Flight flight, AdvancedFlightSearchRequest request) {
        // Price range filter
        if (request.getMinPrice() != null && flight.getBasePrice().compareTo(request.getMinPrice()) < 0) {
            return false;
        }
        if (request.getMaxPrice() != null && flight.getBasePrice().compareTo(request.getMaxPrice()) > 0) {
            return false;
        }
        
        // Duration filter
        if (flight.getFlightDuration() != null) {
            long durationMinutes = flight.getFlightDuration().toMinutes();
            if (request.getMinDuration() != null && durationMinutes < request.getMinDuration()) {
                return false;
            }
            if (request.getMaxDuration() != null && durationMinutes > request.getMaxDuration()) {
                return false;
            }
        }
        
        // Stops filter
        if (request.getStops() != null && flight.getStops() != request.getStops()) {
            return false;
        }
        
        // Airline filter
        if (request.getAirline() != null && !request.getAirline().equalsIgnoreCase(flight.getAirline())) {
            return false;
        }
        
        // Time preference filter
        if (!applyTimePreferenceFilter(flight, request)) {
            return false;
        }
        
        // Hidden flights filter
        if (!request.getIncludeHidden() && flight.getStatus() == com.xyzstore.immortal_airlines.model.FlightStatus.CANCELLED) {
            return false;
        }
        
        return true;
    }
    
    private boolean applyTimePreferenceFilter(Flight flight, AdvancedFlightSearchRequest request) {
        LocalTime departureTime = flight.getDepartureTime().toLocalTime();
        
        switch (request.getDepartureTimePreference().toLowerCase()) {
            case "morning":
                return departureTime.isAfter(LocalTime.of(5, 0)) && departureTime.isBefore(LocalTime.of(12, 0));
            case "afternoon":
                return departureTime.isAfter(LocalTime.of(12, 0)) && departureTime.isBefore(LocalTime.of(17, 0));
            case "evening":
                return departureTime.isAfter(LocalTime.of(17, 0)) && departureTime.isBefore(LocalTime.of(21, 0));
            case "night":
                return departureTime.isAfter(LocalTime.of(21, 0)) || departureTime.isBefore(LocalTime.of(5, 0));
            case "any":
            default:
                return true;
        }
    }
    
    private AdvancedFlightSearchResponse convertToResponse(Flight flight, AdvancedFlightSearchRequest request) {
        AdvancedFlightSearchResponse response = new AdvancedFlightSearchResponse();
        
        // Basic flight information
        response.setDepartureTime(flight.getDepartureTime().toString());
        response.setArrivalTime(flight.getArrivalTime().toString());
        response.setDuration(flight.getFlightDuration());
        response.setPrice(calculateFlightPrice(flight, request));
        response.setStops(flight.getStops());
        response.setAirline(flight.getAirline());
        response.setAirlineLogo(flight.getAirlineLogo());
        response.setFlightNumber(flight.getFlightNumber());
        response.setAircraft(flight.getAircraft());
        response.setCarbonEmissions(calculateCarbonEmissions(flight));
        response.setSelfTransfer(flight.isSelfTransfer());
        
        // Build flight segments
        response.setFlights(buildFlightSegments(flight));
        
        // Build layovers
        response.setLayovers(buildLayovers(flight));
        
        // Baggage information
        response.setBags(buildBaggageInfo(flight));
        
        // Delay information
        response.setDelay(buildDelayInfo(flight));
        
        // Price history
        response.setPriceHistory(buildPriceHistory(flight));
        
        // Booking token
        response.setBookingToken(generateBookingToken(flight, request));
        
        return response;
    }
    
    private BigDecimal calculateFlightPrice(Flight flight, AdvancedFlightSearchRequest request) {
        return flightPricingService.calculatePrice(flight, request.getTravelClass(), request.getAdults());
    }
    
    private BigDecimal calculateCarbonEmissions(Flight flight) {
        if (flight.getCarbonEmissions() != null) {
            return flight.getCarbonEmissions();
        }
        return carbonEmissionService.calculateEmissions(flight);
    }
    
    private List<AdvancedFlightSearchResponse.FlightSegment> buildFlightSegments(Flight flight) {
        List<AdvancedFlightSearchResponse.FlightSegment> segments = new ArrayList<>();
        
        AdvancedFlightSearchResponse.FlightSegment segment = new AdvancedFlightSearchResponse.FlightSegment();
        
        // Departure airport info
        AdvancedFlightSearchResponse.AirportInfo departureAirport = new AdvancedFlightSearchResponse.AirportInfo();
        departureAirport.setAirportName(flight.getDepartureAirportName());
        departureAirport.setAirportCode(flight.getOrigin());
        departureAirport.setTime(flight.getDepartureTime());
        segment.setDepartureAirport(departureAirport);
        
        // Arrival airport info
        AdvancedFlightSearchResponse.AirportInfo arrivalAirport = new AdvancedFlightSearchResponse.AirportInfo();
        arrivalAirport.setAirportName(flight.getArrivalAirportName());
        arrivalAirport.setAirportCode(flight.getDestination());
        arrivalAirport.setTime(flight.getArrivalTime());
        segment.setArrivalAirport(arrivalAirport);
        
        segment.setDuration(flight.getFlightDuration());
        segment.setAirline(flight.getAirline());
        segment.setAirlineLogo(flight.getAirlineLogo());
        segment.setFlightNumber(flight.getFlightNumber());
        segment.setAircraft(flight.getAircraft());
        segment.setSeat("Standard"); // This could be enhanced based on travel class
        segment.setLegroom("Standard");
        
        segments.add(segment);
        return segments;
    }
    
    private List<AdvancedFlightSearchResponse.Layover> buildLayovers(Flight flight) {
        // For now, return empty list for direct flights
        // This would be enhanced when we implement connecting flights
        return new ArrayList<>();
    }
    
    private AdvancedFlightSearchResponse.BaggageInfo buildBaggageInfo(Flight flight) {
        AdvancedFlightSearchResponse.BaggageInfo baggageInfo = new AdvancedFlightSearchResponse.BaggageInfo();
        baggageInfo.setCarryOn(flight.getCarryOnBags());
        baggageInfo.setChecked(flight.getCheckedBags());
        return baggageInfo;
    }
    
    private AdvancedFlightSearchResponse.DelayInfo buildDelayInfo(Flight flight) {
        AdvancedFlightSearchResponse.DelayInfo delayInfo = new AdvancedFlightSearchResponse.DelayInfo();
        delayInfo.setValues(false);
        delayInfo.setText("0");
        return delayInfo;
    }
    
    private AdvancedFlightSearchResponse.PriceRange buildPriceHistory(Flight flight) {
        AdvancedFlightSearchResponse.PriceRange priceRange = new AdvancedFlightSearchResponse.PriceRange();
        priceRange.setCurrent(flight.getBasePrice());
        priceRange.setLow(flight.getBasePrice().multiply(BigDecimal.valueOf(0.8)));
        priceRange.setTypical(flight.getBasePrice());
        priceRange.setHigh(flight.getBasePrice().multiply(BigDecimal.valueOf(1.2)));
        return priceRange;
    }
    
    private String generateBookingToken(Flight flight, AdvancedFlightSearchRequest request) {
        // Simple token generation - in production, this would be more sophisticated
        return String.format("%s_%s_%s_%s_%s", 
            flight.getId(), 
            request.getDepartureId(), 
            request.getArrivalId(), 
            request.getOutboundDate(), 
            System.currentTimeMillis());
    }
    
    private List<AdvancedFlightSearchResponse> rankFlights(List<AdvancedFlightSearchResponse> flights, SearchType searchType) {
        switch (searchType) {
            case CHEAP:
                return flights.stream()
                    .sorted((a, b) -> a.getPrice().compareTo(b.getPrice()))
                    .collect(Collectors.toList());
            case FAST:
                return flights.stream()
                    .sorted((a, b) -> Long.compare(
                        a.getDuration().toMinutes(), 
                        b.getDuration().toMinutes()))
                    .collect(Collectors.toList());
            case BEST:
            default:
                return flights.stream()
                    .sorted((a, b) -> {
                        // Best ranking: combination of price, duration, and convenience
                        BigDecimal priceScore = a.getPrice().divide(b.getPrice());
                        double durationScore = (double) b.getDuration().toMinutes() / a.getDuration().toMinutes();
                        double stopsScore = (double) (b.getStops() + 1) / (a.getStops() + 1);
                        
                        double totalScore = priceScore.doubleValue() * 0.4 + durationScore * 0.4 + stopsScore * 0.2;
                        return Double.compare(totalScore, 1.0);
                    })
                    .collect(Collectors.toList());
        }
    }
}