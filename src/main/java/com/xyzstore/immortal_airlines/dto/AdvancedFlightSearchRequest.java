package com.xyzstore.immortal_airlines.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xyzstore.immortal_airlines.model.SeatClass;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AdvancedFlightSearchRequest {
    
    @Size(min = 3, max = 3, message = "Departure airport code must be 3 characters")
    private String departureId;
    
    @Size(min = 3, max = 3, message = "Arrival airport code must be 3 characters")
    private String arrivalId;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate outboundDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate returnDate; // For round-trip searches
    
    private TravelClass travelClass = TravelClass.ECONOMY;
    
    private Integer adults = 1;
    private Integer children = 0;
    private Integer infantsOnLap = 0;
    private Integer infantsInSeat = 0;
    
    private SearchType searchType = SearchType.BEST; // best, cheap, fast
    
    private Integer stops = null; // null = any, 0 = direct, 1 = 1 stop, etc.
    
    private BigDecimal maxPrice;
    private BigDecimal minPrice;
    
    private Integer maxDuration; // in minutes
    private Integer minDuration; // in minutes
    
    @Pattern(regexp = "^(morning|afternoon|evening|night|any)$", message = "Invalid time preference")
    private String departureTimePreference = "any";
    
    @Pattern(regexp = "^(morning|afternoon|evening|night|any)$", message = "Invalid time preference")
    private String arrivalTimePreference = "any";
    
    private String airline; // Filter by specific airline
    private Boolean includeHidden = false;
    
    private String currency = "USD";
    private String languageCode = "en-US";
    
    // Pagination
    private Integer page = 0;
    private Integer size = 10;
    
    // Getters and Setters
    public String getDepartureId() {
        return departureId;
    }
    
    public void setDepartureId(String departureId) {
        this.departureId = departureId;
    }
    
    public String getArrivalId() {
        return arrivalId;
    }
    
    public void setArrivalId(String arrivalId) {
        this.arrivalId = arrivalId;
    }
    
    public LocalDate getOutboundDate() {
        return outboundDate;
    }
    
    public void setOutboundDate(LocalDate outboundDate) {
        this.outboundDate = outboundDate;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public TravelClass getTravelClass() {
        return travelClass;
    }
    
    public void setTravelClass(TravelClass travelClass) {
        this.travelClass = travelClass;
    }
    
    public Integer getAdults() {
        return adults;
    }
    
    public void setAdults(Integer adults) {
        this.adults = adults;
    }
    
    public Integer getChildren() {
        return children;
    }
    
    public void setChildren(Integer children) {
        this.children = children;
    }
    
    public Integer getInfantsOnLap() {
        return infantsOnLap;
    }
    
    public void setInfantsOnLap(Integer infantsOnLap) {
        this.infantsOnLap = infantsOnLap;
    }
    
    public Integer getInfantsInSeat() {
        return infantsInSeat;
    }
    
    public void setInfantsInSeat(Integer infantsInSeat) {
        this.infantsInSeat = infantsInSeat;
    }
    
    public SearchType getSearchType() {
        return searchType;
    }
    
    public void setSearchType(SearchType searchType) {
        this.searchType = searchType;
    }
    
    public Integer getStops() {
        return stops;
    }
    
    public void setStops(Integer stops) {
        this.stops = stops;
    }
    
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    public Integer getMaxDuration() {
        return maxDuration;
    }
    
    public void setMaxDuration(Integer maxDuration) {
        this.maxDuration = maxDuration;
    }
    
    public Integer getMinDuration() {
        return minDuration;
    }
    
    public void setMinDuration(Integer minDuration) {
        this.minDuration = minDuration;
    }
    
    public String getDepartureTimePreference() {
        return departureTimePreference;
    }
    
    public void setDepartureTimePreference(String departureTimePreference) {
        this.departureTimePreference = departureTimePreference;
    }
    
    public String getArrivalTimePreference() {
        return arrivalTimePreference;
    }
    
    public void setArrivalTimePreference(String arrivalTimePreference) {
        this.arrivalTimePreference = arrivalTimePreference;
    }
    
    public String getAirline() {
        return airline;
    }
    
    public void setAirline(String airline) {
        this.airline = airline;
    }
    
    public Boolean getIncludeHidden() {
        return includeHidden;
    }
    
    public void setIncludeHidden(Boolean includeHidden) {
        this.includeHidden = includeHidden;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getLanguageCode() {
        return languageCode;
    }
    
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getSize() {
        return size;
    }
    
    public void setSize(Integer size) {
        this.size = size;
    }
}