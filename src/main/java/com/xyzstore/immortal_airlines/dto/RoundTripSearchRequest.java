package com.xyzstore.immortal_airlines.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public class RoundTripSearchRequest {
    
    @NotNull(message = "Departure airport is required")
    private String departureId;
    
    @NotNull(message = "Arrival airport is required")
    private String arrivalId;
    
    @NotNull(message = "Outbound date is required")
    private LocalDate outboundDate;
    
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;
    
    @NotNull(message = "Travel class is required")
    private TravelClass travelClass;
    
    private int adults = 1;
    private int children = 0;
    private int infants = 0;
    
    private String currency = "USD";
    private String locale = "en-US";
    
    // Advanced filters
    private String searchType = "best"; // best, cheap, fast
    private Integer maxStops = 2;
    private Integer minDuration;
    private Integer maxDuration;
    private String airline;
    private String departureTimePreference = "any"; // morning, afternoon, evening, night, any
    private String returnTimePreference = "any"; // morning, afternoon, evening, night, any
    
    public RoundTripSearchRequest() {}
    
    public String getDepartureId() { return departureId; }
    public void setDepartureId(String departureId) { this.departureId = departureId; }
    
    public String getArrivalId() { return arrivalId; }
    public void setArrivalId(String arrivalId) { this.arrivalId = arrivalId; }
    
    public LocalDate getOutboundDate() { return outboundDate; }
    public void setOutboundDate(LocalDate outboundDate) { this.outboundDate = outboundDate; }
    
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    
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
    
    public String getSearchType() { return searchType; }
    public void setSearchType(String searchType) { this.searchType = searchType; }
    
    public Integer getMaxStops() { return maxStops; }
    public void setMaxStops(Integer maxStops) { this.maxStops = maxStops; }
    
    public Integer getMinDuration() { return minDuration; }
    public void setMinDuration(Integer minDuration) { this.minDuration = minDuration; }
    
    public Integer getMaxDuration() { return maxDuration; }
    public void setMaxDuration(Integer maxDuration) { this.maxDuration = maxDuration; }
    
    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }
    
    public String getDepartureTimePreference() { return departureTimePreference; }
    public void setDepartureTimePreference(String departureTimePreference) { this.departureTimePreference = departureTimePreference; }
    
    public String getReturnTimePreference() { return returnTimePreference; }
    public void setReturnTimePreference(String returnTimePreference) { this.returnTimePreference = returnTimePreference; }
}