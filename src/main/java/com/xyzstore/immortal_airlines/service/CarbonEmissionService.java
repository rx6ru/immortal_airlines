package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.Flight;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CarbonEmissionService {
    
    // Carbon emission factors (kg CO2 per passenger per km)
    private static final BigDecimal SHORT_HAUL_FACTOR = new BigDecimal("0.18");  // < 1000km
    private static final BigDecimal MEDIUM_HAUL_FACTOR = new BigDecimal("0.15");  // 1000-3500km
    private static final BigDecimal LONG_HAUL_FACTOR = new BigDecimal("0.12");   // > 3500km
    
    // Aircraft type multipliers
    private static final BigDecimal NARROW_BODY_MULTIPLIER = new BigDecimal("1.0");
    private static final BigDecimal WIDE_BODY_MULTIPLIER = new BigDecimal("0.85");
    private static final BigDecimal REGIONAL_MULTIPLIER = new BigDecimal("1.2");
    
    public BigDecimal calculateEmissions(Flight flight) {
        if (flight.getOrigin() == null || flight.getDestination() == null) {
            return BigDecimal.ZERO;
        }
        
        // Calculate distance between airports (simplified - in real implementation would use proper distance calculation)
        BigDecimal distance = calculateDistance(flight.getOrigin(), flight.getDestination());
        
        // Determine emission factor based on distance
        BigDecimal emissionFactor = getEmissionFactor(distance);
        
        // Apply aircraft type multiplier
        BigDecimal aircraftMultiplier = getAircraftMultiplier(flight.getAircraftType());
        
        // Calculate base emissions
        BigDecimal baseEmissions = distance.multiply(emissionFactor).multiply(aircraftMultiplier);
        
        // Apply load factor adjustment (assume 80% load factor)
        BigDecimal loadFactorAdjustment = new BigDecimal("1.25"); // 1/0.8
        
        return baseEmissions.multiply(loadFactorAdjustment).setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateDistance(String origin, String destination) {
        // Simplified distance calculation - in real implementation would use proper geographic distance calculation
        // This is a placeholder that returns a reasonable distance based on common routes
        
        // Common route distances in km (simplified)
        if ((origin.equals("JFK") && destination.equals("LAX")) || 
            (origin.equals("LAX") && destination.equals("JFK"))) {
            return new BigDecimal("3980");
        } else if ((origin.equals("JFK") && destination.equals("LHR")) || 
                   (origin.equals("LHR") && destination.equals("JFK"))) {
            return new BigDecimal("5540");
        } else if ((origin.equals("LAX") && destination.equals("LHR")) || 
                   (origin.equals("LHR") && destination.equals("LAX"))) {
            return new BigDecimal("8760");
        } else if ((origin.equals("JFK") && destination.equals("ORD")) || 
                   (origin.equals("ORD") && destination.equals("JFK"))) {
            return new BigDecimal("1190");
        } else if ((origin.equals("LAX") && destination.equals("SFO")) || 
                   (origin.equals("SFO") && destination.equals("LAX"))) {
            return new BigDecimal("540");
        }
        
        // Default distance for unknown routes
        return new BigDecimal("2000");
    }
    
    private BigDecimal getEmissionFactor(BigDecimal distance) {
        if (distance.compareTo(new BigDecimal("1000")) < 0) {
            return SHORT_HAUL_FACTOR;
        } else if (distance.compareTo(new BigDecimal("3500")) < 0) {
            return MEDIUM_HAUL_FACTOR;
        } else {
            return LONG_HAUL_FACTOR;
        }
    }
    
    private BigDecimal getAircraftMultiplier(String aircraftType) {
        if (aircraftType == null) {
            return NARROW_BODY_MULTIPLIER;
        }
        
        String type = aircraftType.toLowerCase();
        if (type.contains("wide") || type.contains("777") || type.contains("787") || type.contains("a350") || type.contains("a380")) {
            return WIDE_BODY_MULTIPLIER;
        } else if (type.contains("regional") || type.contains("crj") || type.contains("erj") || type.contains("atr")) {
            return REGIONAL_MULTIPLIER;
        } else {
            return NARROW_BODY_MULTIPLIER;
        }
    }
    
    public String getEmissionCategory(BigDecimal emissions) {
        if (emissions.compareTo(new BigDecimal("100")) < 0) {
            return "Low";
        } else if (emissions.compareTo(new BigDecimal("300")) < 0) {
            return "Medium";
        } else if (emissions.compareTo(new BigDecimal("600")) < 0) {
            return "High";
        } else {
            return "Very High";
        }
    }
    
    public BigDecimal getOffsetCost(BigDecimal emissions) {
        // Assume $15 per ton of CO2
        BigDecimal costPerTon = new BigDecimal("15");
        BigDecimal tons = emissions.divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);
        return tons.multiply(costPerTon).setScale(2, RoundingMode.HALF_UP);
    }
}