package com.xyzstore.immortal_airlines.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

public class AdvancedFlightSearchResponse {
    
    private String departureTime;
    private String arrivalTime;
    private Duration duration;
    private BigDecimal price;
    private int stops;
    private String airline;
    private String airlineLogo;
    private String flightNumber;
    private String aircraft;
    private String seatType;
    private BigDecimal carbonEmissions;
    private boolean selfTransfer;
    private List<FlightSegment> flights;
    private List<Layover> layovers;
    private BaggageInfo bags;
    private DelayInfo delay;
    private PriceRange priceHistory;
    private String bookingToken;
    
    // Getters and Setters
    public String getDepartureTime() {
        return departureTime;
    }
    
    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }
    
    public String getArrivalTime() {
        return arrivalTime;
    }
    
    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public Duration getDuration() {
        return duration;
    }
    
    public void setDuration(Duration duration) {
        this.duration = duration;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public int getStops() {
        return stops;
    }
    
    public void setStops(int stops) {
        this.stops = stops;
    }
    
    public String getAirline() {
        return airline;
    }
    
    public void setAirline(String airline) {
        this.airline = airline;
    }
    
    public String getAirlineLogo() {
        return airlineLogo;
    }
    
    public void setAirlineLogo(String airlineLogo) {
        this.airlineLogo = airlineLogo;
    }
    
    public String getFlightNumber() {
        return flightNumber;
    }
    
    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    
    public String getAircraft() {
        return aircraft;
    }
    
    public void setAircraft(String aircraft) {
        this.aircraft = aircraft;
    }
    
    public String getSeatType() {
        return seatType;
    }
    
    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }
    
    public BigDecimal getCarbonEmissions() {
        return carbonEmissions;
    }
    
    public void setCarbonEmissions(BigDecimal carbonEmissions) {
        this.carbonEmissions = carbonEmissions;
    }
    
    public boolean isSelfTransfer() {
        return selfTransfer;
    }
    
    public void setSelfTransfer(boolean selfTransfer) {
        this.selfTransfer = selfTransfer;
    }
    
    public List<FlightSegment> getFlights() {
        return flights;
    }
    
    public void setFlights(List<FlightSegment> flights) {
        this.flights = flights;
    }
    
    public List<Layover> getLayovers() {
        return layovers;
    }
    
    public void setLayovers(List<Layover> layovers) {
        this.layovers = layovers;
    }
    
    public BaggageInfo getBags() {
        return bags;
    }
    
    public void setBags(BaggageInfo bags) {
        this.bags = bags;
    }
    
    public DelayInfo getDelay() {
        return delay;
    }
    
    public void setDelay(DelayInfo delay) {
        this.delay = delay;
    }
    
    public PriceRange getPriceHistory() {
        return priceHistory;
    }
    
    public void setPriceHistory(PriceRange priceHistory) {
        this.priceHistory = priceHistory;
    }
    
    public String getBookingToken() {
        return bookingToken;
    }
    
    public void setBookingToken(String bookingToken) {
        this.bookingToken = bookingToken;
    }
    
    // Nested classes for complex data structures
    public static class FlightSegment {
        private AirportInfo departureAirport;
        private AirportInfo arrivalAirport;
        private Duration duration;
        private String airline;
        private String airlineLogo;
        private String flightNumber;
        private String aircraft;
        private String seat;
        private String legroom;
        private List<String> extensions;
        
        // Getters and Setters
        public AirportInfo getDepartureAirport() {
            return departureAirport;
        }
        
        public void setDepartureAirport(AirportInfo departureAirport) {
            this.departureAirport = departureAirport;
        }
        
        public AirportInfo getArrivalAirport() {
            return arrivalAirport;
        }
        
        public void setArrivalAirport(AirportInfo arrivalAirport) {
            this.arrivalAirport = arrivalAirport;
        }
        
        public Duration getDuration() {
            return duration;
        }
        
        public void setDuration(Duration duration) {
            this.duration = duration;
        }
        
        public String getAirline() {
            return airline;
        }
        
        public void setAirline(String airline) {
            this.airline = airline;
        }
        
        public String getAirlineLogo() {
            return airlineLogo;
        }
        
        public void setAirlineLogo(String airlineLogo) {
            this.airlineLogo = airlineLogo;
        }
        
        public String getFlightNumber() {
            return flightNumber;
        }
        
        public void setFlightNumber(String flightNumber) {
            this.flightNumber = flightNumber;
        }
        
        public String getAircraft() {
            return aircraft;
        }
        
        public void setAircraft(String aircraft) {
            this.aircraft = aircraft;
        }
        
        public String getSeat() {
            return seat;
        }
        
        public void setSeat(String seat) {
            this.seat = seat;
        }
        
        public String getLegroom() {
            return legroom;
        }
        
        public void setLegroom(String legroom) {
            this.legroom = legroom;
        }
        
        public List<String> getExtensions() {
            return extensions;
        }
        
        public void setExtensions(List<String> extensions) {
            this.extensions = extensions;
        }
    }
    
    public static class AirportInfo {
        private String airportName;
        private String airportCode;
        private LocalDateTime time;
        
        // Getters and Setters
        public String getAirportName() {
            return airportName;
        }
        
        public void setAirportName(String airportName) {
            this.airportName = airportName;
        }
        
        public String getAirportCode() {
            return airportCode;
        }
        
        public void setAirportCode(String airportCode) {
            this.airportCode = airportCode;
        }
        
        public LocalDateTime getTime() {
            return time;
        }
        
        public void setTime(LocalDateTime time) {
            this.time = time;
        }
    }
    
    public static class Layover {
        private String airportCode;
        private String airportName;
        private String durationLabel;
        private Duration duration;
        private String city;
        
        // Getters and Setters
        public String getAirportCode() {
            return airportCode;
        }
        
        public void setAirportCode(String airportCode) {
            this.airportCode = airportCode;
        }
        
        public String getAirportName() {
            return airportName;
        }
        
        public void setAirportName(String airportName) {
            this.airportName = airportName;
        }
        
        public String getDurationLabel() {
            return durationLabel;
        }
        
        public void setDurationLabel(String durationLabel) {
            this.durationLabel = durationLabel;
        }
        
        public Duration getDuration() {
            return duration;
        }
        
        public void setDuration(Duration duration) {
            this.duration = duration;
        }
        
        public String getCity() {
            return city;
        }
        
        public void setCity(String city) {
            this.city = city;
        }
    }
    
    public static class BaggageInfo {
        private Integer carryOn;
        private Integer checked;
        
        // Getters and Setters
        public Integer getCarryOn() {
            return carryOn;
        }
        
        public void setCarryOn(Integer carryOn) {
            this.carryOn = carryOn;
        }
        
        public Integer getChecked() {
            return checked;
        }
        
        public void setChecked(Integer checked) {
            this.checked = checked;
        }
    }
    
    public static class DelayInfo {
        private Boolean values;
        private String text;
        
        // Getters and Setters
        public Boolean getValues() {
            return values;
        }
        
        public void setValues(Boolean values) {
            this.values = values;
        }
        
        public String getText() {
            return text;
        }
        
        public void setText(String text) {
            this.text = text;
        }
    }
    
    public static class PriceRange {
        private BigDecimal current;
        private BigDecimal low;
        private BigDecimal typical;
        private BigDecimal high;
        
        // Getters and Setters
        public BigDecimal getCurrent() {
            return current;
        }
        
        public void setCurrent(BigDecimal current) {
            this.current = current;
        }
        
        public BigDecimal getLow() {
            return low;
        }
        
        public void setLow(BigDecimal low) {
            this.low = low;
        }
        
        public BigDecimal getTypical() {
            return typical;
        }
        
        public void setTypical(BigDecimal typical) {
            this.typical = typical;
        }
        
        public BigDecimal getHigh() {
            return high;
        }
        
        public void setHigh(BigDecimal high) {
            this.high = high;
        }
    }
}