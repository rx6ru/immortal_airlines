package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.dto.TravelClass;
import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.model.SeatClass;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class FlightPricingService {
    
    // Base multipliers for different travel classes
    private static final BigDecimal ECONOMY_MULTIPLIER = BigDecimal.ONE;
    private static final BigDecimal PREMIUM_ECONOMY_MULTIPLIER = new BigDecimal("1.5");
    private static final BigDecimal BUSINESS_MULTIPLIER = new BigDecimal("3.0");
    private static final BigDecimal FIRST_CLASS_MULTIPLIER = new BigDecimal("5.0");
    
    // Time-based pricing factors
    private static final BigDecimal PEAK_HOUR_FACTOR = new BigDecimal("1.2");
    private static final BigDecimal OFF_PEAK_FACTOR = new BigDecimal("0.9");
    private static final BigDecimal RED_EYE_FACTOR = new BigDecimal("0.8");
    
    // Advance booking factors
    private static final BigDecimal LAST_MINUTE_FACTOR = new BigDecimal("1.5");
    private static final BigDecimal ADVANCE_BOOKING_FACTOR = new BigDecimal("0.85");
    
    // Demand-based pricing
    private static final BigDecimal HIGH_DEMAND_FACTOR = new BigDecimal("1.3");
    private static final BigDecimal LOW_DEMAND_FACTOR = new BigDecimal("0.8");
    
    public BigDecimal calculatePrice(Flight flight, TravelClass travelClass, int passengerCount) {
        BigDecimal basePrice = flight.getBasePrice();
        
        // Apply travel class multiplier
        BigDecimal classMultiplier = getTravelClassMultiplier(travelClass);
        
        // Apply time-based pricing
        BigDecimal timeFactor = getTimeFactor(flight.getDepartureTime());
        
        // Apply advance booking factor
        BigDecimal bookingFactor = getAdvanceBookingFactor(LocalDateTime.now(), flight.getDepartureTime());
        
        // Apply demand-based pricing (simplified - would use actual demand data)
        BigDecimal demandFactor = getDemandFactor(flight);
        
        // Calculate final price
        BigDecimal finalPrice = basePrice
            .multiply(classMultiplier)
            .multiply(timeFactor)
            .multiply(bookingFactor)
            .multiply(demandFactor)
            .multiply(BigDecimal.valueOf(passengerCount));
        
        return finalPrice.setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal getTravelClassMultiplier(TravelClass travelClass) {
        switch (travelClass) {
            case PREMIUM_ECONOMY:
                return PREMIUM_ECONOMY_MULTIPLIER;
            case BUSINESS:
                return BUSINESS_MULTIPLIER;
            case FIRST:
                return FIRST_CLASS_MULTIPLIER;
            case ECONOMY:
            default:
                return ECONOMY_MULTIPLIER;
        }
    }
    
    private BigDecimal getTimeFactor(LocalDateTime departureTime) {
        int hour = departureTime.getHour();
        
        // Peak hours: 7-9 AM and 5-7 PM
        if ((hour >= 7 && hour <= 9) || (hour >= 17 && hour <= 19)) {
            return PEAK_HOUR_FACTOR;
        }
        // Red-eye flights: 10 PM - 6 AM
        else if (hour >= 22 || hour <= 6) {
            return RED_EYE_FACTOR;
        }
        // Off-peak hours
        else {
            return OFF_PEAK_FACTOR;
        }
    }
    
    private BigDecimal getAdvanceBookingFactor(LocalDateTime bookingTime, LocalDateTime departureTime) {
        long daysUntilDeparture = ChronoUnit.DAYS.between(bookingTime, departureTime);
        
        // Last minute booking (within 3 days)
        if (daysUntilDeparture <= 3) {
            return LAST_MINUTE_FACTOR;
        }
        // Advance booking (more than 60 days)
        else if (daysUntilDeparture > 60) {
            return ADVANCE_BOOKING_FACTOR;
        }
        // Standard booking
        else {
            return BigDecimal.ONE;
        }
    }
    
    private BigDecimal getDemandFactor(Flight flight) {
        // Simplified demand calculation based on available seats
        int availableSeats = flight.getAvailableSeats();
        int totalSeats = flight.getTotalSeats();
        
        if (totalSeats == 0) {
            return BigDecimal.ONE;
        }
        
        double availabilityRatio = (double) availableSeats / totalSeats;
        
        // High demand (less than 20% seats available)
        if (availabilityRatio < 0.2) {
            return HIGH_DEMAND_FACTOR;
        }
        // Low demand (more than 80% seats available)
        else if (availabilityRatio > 0.8) {
            return LOW_DEMAND_FACTOR;
        }
        // Normal demand
        else {
            return BigDecimal.ONE;
        }
    }
    
    public BigDecimal getSeatClassPrice(Flight flight, SeatClass seatClass) {
        BigDecimal basePrice = flight.getBasePrice();
        
        switch (seatClass) {
            case BUSINESS:
                return basePrice.multiply(BUSINESS_MULTIPLIER);
            case FIRST_CLASS:
                return basePrice.multiply(FIRST_CLASS_MULTIPLIER);
            case ECONOMY:
            default:
                return basePrice;
        }
    }
    
    public BigDecimal calculateRefundAmount(BigDecimal originalPrice, LocalDateTime bookingTime, LocalDateTime cancellationTime) {
        long hoursSinceBooking = ChronoUnit.HOURS.between(bookingTime, cancellationTime);
        
        // Full refund within 24 hours
        if (hoursSinceBooking <= 24) {
            return originalPrice;
        }
        // 50% refund after 24 hours
        else {
            return originalPrice.multiply(new BigDecimal("0.5"));
        }
    }
}