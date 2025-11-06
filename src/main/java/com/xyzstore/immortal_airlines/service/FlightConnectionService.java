package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightConnectionService {
    
    private final FlightRepository flightRepository;
    
    @Autowired
    public FlightConnectionService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }
    
    /**
     * Find connecting flights between two airports with a maximum of 2 stops
     */
    public List<List<Flight>> findConnectingFlights(String origin, String destination, LocalDateTime departureDate) {
        List<List<Flight>> allRoutes = new ArrayList<>();
        
        // Direct flights (0 stops)
        LocalDateTime startOfDay = departureDate.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        List<Flight> directFlights = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
            origin, destination, startOfDay, endOfDay, null)
            .getContent();
        
        for (Flight directFlight : directFlights) {
            List<Flight> route = new ArrayList<>();
            route.add(directFlight);
            allRoutes.add(route);
        }
        
        // One-stop flights (1 stop)
        List<List<Flight>> oneStopRoutes = findOneStopFlights(origin, destination, departureDate);
        allRoutes.addAll(oneStopRoutes);
        
        // Two-stop flights (2 stops)
        List<List<Flight>> twoStopRoutes = findTwoStopFlights(origin, destination, departureDate);
        allRoutes.addAll(twoStopRoutes);
        
        return allRoutes;
    }
    
    private List<List<Flight>> findOneStopFlights(String origin, String destination, LocalDateTime departureDate) {
        List<List<Flight>> routes = new ArrayList<>();
        
        // Find all flights from origin that could be first legs
        LocalDateTime startOfDay = departureDate.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        List<Flight> firstLegs = flightRepository.findByOriginAndDepartureTimeBetween(
            origin, startOfDay, endOfDay);
        
        for (Flight firstLeg : firstLegs) {
            String connectingAirport = firstLeg.getDestination();
            
            // Find connecting flights from the connecting airport to destination
            LocalDateTime minConnectionTime = firstLeg.getArrivalTime().plusHours(1); // Minimum 1 hour connection
            LocalDateTime maxConnectionTime = firstLeg.getArrivalTime().plusHours(12); // Maximum 12 hour connection
            
            List<Flight> connectingFlights = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
                connectingAirport, destination, minConnectionTime, maxConnectionTime, null)
                .getContent();
            
            for (Flight connectingFlight : connectingFlights) {
                if (isValidConnection(firstLeg, connectingFlight)) {
                    List<Flight> route = new ArrayList<>();
                    route.add(firstLeg);
                    route.add(connectingFlight);
                    routes.add(route);
                }
            }
        }
        
        return routes;
    }
    
    private List<List<Flight>> findTwoStopFlights(String origin, String destination, LocalDateTime departureDate) {
        List<List<Flight>> routes = new ArrayList<>();
        
        // Find all flights from origin that could be first legs
        LocalDateTime startOfDay = departureDate.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        List<Flight> firstLegs = flightRepository.findByOriginAndDepartureTimeBetween(
            origin, startOfDay, endOfDay);
        
        for (Flight firstLeg : firstLegs) {
            String firstConnectingAirport = firstLeg.getDestination();
            
            // Find flights from first connecting airport to second connecting airport
            LocalDateTime minSecondLegDeparture = firstLeg.getArrivalTime().plusHours(1);
            LocalDateTime maxSecondLegDeparture = firstLeg.getArrivalTime().plusHours(12);
            
            List<Flight> secondLegs = flightRepository.findByOriginAndDepartureTimeBetween(
                firstConnectingAirport, minSecondLegDeparture, maxSecondLegDeparture);
            
            for (Flight secondLeg : secondLegs) {
                String secondConnectingAirport = secondLeg.getDestination();
                
                // Find flights from second connecting airport to final destination
                LocalDateTime minThirdLegDeparture = secondLeg.getArrivalTime().plusHours(1);
                LocalDateTime maxThirdLegDeparture = secondLeg.getArrivalTime().plusHours(12);
                
                List<Flight> thirdLegs = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
                    secondConnectingAirport, destination, minThirdLegDeparture, maxThirdLegDeparture, null)
                    .getContent();
                
                for (Flight thirdLeg : thirdLegs) {
                    if (isValidConnection(firstLeg, secondLeg) && isValidConnection(secondLeg, thirdLeg)) {
                        List<Flight> route = new ArrayList<>();
                        route.add(firstLeg);
                        route.add(secondLeg);
                        route.add(thirdLeg);
                        routes.add(route);
                    }
                }
            }
        }
        
        return routes;
    }
    
    private boolean isValidConnection(Flight firstFlight, Flight connectingFlight) {
        // Check if connection time is reasonable (1-12 hours)
        Duration connectionTime = Duration.between(firstFlight.getArrivalTime(), connectingFlight.getDepartureTime());
        
        if (connectionTime.isNegative() || connectionTime.toHours() > 12) {
            return false;
        }
        
        // Check if connection time is sufficient (at least 1 hour for domestic, 2 hours for international)
        long minConnectionTime = isInternationalConnection(firstFlight, connectingFlight) ? 2 : 1;
        
        return connectionTime.toHours() >= minConnectionTime;
    }
    
    private boolean isInternationalConnection(Flight firstFlight, Flight connectingFlight) {
        // Simplified international connection detection
        // In a real implementation, this would check airport codes against international airport lists
        return !firstFlight.getOrigin().equals(connectingFlight.getDestination()) &&
               (firstFlight.getDestination().length() == 4 || connectingFlight.getDestination().length() == 4);
    }
    
    /**
     * Calculate total duration for a multi-flight route including connection times
     */
    public Duration calculateTotalRouteDuration(List<Flight> route) {
        if (route.isEmpty()) {
            return Duration.ZERO;
        }
        
        LocalDateTime firstDeparture = route.get(0).getDepartureTime();
        LocalDateTime lastArrival = route.get(route.size() - 1).getArrivalTime();
        
        return Duration.between(firstDeparture, lastArrival);
    }
    
    /**
     * Calculate total flight time (excluding connection times)
     */
    public Duration calculateTotalFlightTime(List<Flight> route) {
        return route.stream()
            .map(flight -> flight.getFlightDuration())
            .reduce(Duration.ZERO, Duration::plus);
    }
    
    /**
     * Calculate connection times between flights
     */
    public List<Duration> calculateConnectionTimes(List<Flight> route) {
        List<Duration> connectionTimes = new ArrayList<>();
        
        for (int i = 0; i < route.size() - 1; i++) {
            Flight arrivalFlight = route.get(i);
            Flight departureFlight = route.get(i + 1);
            
            Duration connectionTime = Duration.between(arrivalFlight.getArrivalTime(), departureFlight.getDepartureTime());
            connectionTimes.add(connectionTime);
        }
        
        return connectionTimes;
    }
    
    /**
     * Determine if a route requires self-transfer (passenger must collect and recheck baggage)
     */
    public boolean requiresSelfTransfer(List<Flight> route) {
        if (route.size() <= 1) {
            return false;
        }
        
        // Check if all flights are operated by the same airline
        String firstAirline = route.get(0).getAirline();
        boolean sameAirline = route.stream()
            .allMatch(flight -> firstAirline.equals(flight.getAirline()));
        
        // Check if it's a codeshare or interline agreement (simplified)
        // In a real implementation, this would check airline partnerships
        
        // Self-transfer is required if:
        // 1. Different airlines operate the flights
        // 2. No interline agreement exists
        // 3. Connection is not protected by the airline
        
        return !sameAirline;
    }
    
    /**
     * Find the best routes based on different criteria
     */
    public List<List<Flight>> findBestRoutes(List<List<Flight>> routes, String criteria) {
        switch (criteria.toLowerCase()) {
            case "fastest":
                return routes.stream()
                    .sorted((a, b) -> calculateTotalRouteDuration(a).compareTo(calculateTotalRouteDuration(b)))
                    .limit(5)
                    .collect(Collectors.toList());
                    
            case "cheapest":
                return routes.stream()
                    .sorted((a, b) -> calculateTotalPrice(a).compareTo(calculateTotalPrice(b)))
                    .limit(5)
                    .collect(Collectors.toList());
                    
            case "best":
            default:
                return routes.stream()
                    .sorted((a, b) -> {
                        // Best: combination of duration, price, and convenience
                        Duration durationA = calculateTotalRouteDuration(a);
                        Duration durationB = calculateTotalRouteDuration(b);
                        BigDecimal priceA = calculateTotalPrice(a);
                        BigDecimal priceB = calculateTotalPrice(b);
                        int stopsA = a.size() - 1;
                        int stopsB = b.size() - 1;
                        
                        // Prefer fewer stops, shorter duration, reasonable price
                        if (stopsA != stopsB) {
                            return Integer.compare(stopsA, stopsB);
                        }
                        if (!durationA.equals(durationB)) {
                            return durationA.compareTo(durationB);
                        }
                        return priceA.compareTo(priceB);
                    })
                    .limit(5)
                    .collect(Collectors.toList());
        }
    }
    
    private BigDecimal calculateTotalPrice(List<Flight> route) {
        return route.stream()
            .map(Flight::getBasePrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}