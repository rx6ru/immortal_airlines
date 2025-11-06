package com.xyzstore.immortal_airlines.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public class MultiCitySearchRequest {
    
    @NotNull(message = "At least one segment is required")
    private List<Segment> segments;
    
    @NotNull(message = "Travel class is required")
    private TravelClass travelClass;
    
    @Positive(message = "Number of adults must be positive")
    private int adults = 1;
    
    @Positive(message = "Number of children must be positive")
    private int children = 0;
    
    @Positive(message = "Number of infants must be positive")
    private int infants = 0;
    
    private String currency = "USD";
    private String locale = "en-US";
    
    public static class Segment {
        @NotNull(message = "Departure airport is required")
        private String departureId;
        
        @NotNull(message = "Arrival airport is required")
        private String arrivalId;
        
        @NotNull(message = "Departure date is required")
        private LocalDate departureDate;
        
        public Segment() {}
        
        public Segment(String departureId, String arrivalId, LocalDate departureDate) {
            this.departureId = departureId;
            this.arrivalId = arrivalId;
            this.departureDate = departureDate;
        }
        
        public String getDepartureId() { return departureId; }
        public void setDepartureId(String departureId) { this.departureId = departureId; }
        
        public String getArrivalId() { return arrivalId; }
        public void setArrivalId(String arrivalId) { this.arrivalId = arrivalId; }
        
        public LocalDate getDepartureDate() { return departureDate; }
        public void setDepartureDate(LocalDate departureDate) { this.departureDate = departureDate; }
    }
    
    public MultiCitySearchRequest() {}
    
    public List<Segment> getSegments() { return segments; }
    public void setSegments(List<Segment> segments) { this.segments = segments; }
    
    public TravelClass getTravelClass() { return travelClass; }
    public void setTravelClass(TravelClass travelClass) { this.travelClass = travelClass; }
    
    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }
    
    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }
    
    public int getInfants() { return infants; }
    public void setInfants(int infants) { this.infants = infants; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
}