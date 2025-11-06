package com.xyzstore.immortal_airlines.dto;

import java.math.BigDecimal;
import java.util.List;

public class MultiCitySearchResponse {
    
    private List<MultiCityRoute> routes;
    private String searchId;
    private boolean success;
    private String errorMessage;
    
    public static class MultiCityRoute {
        private List<AdvancedFlightSearchResponse> segments;
        private BigDecimal totalPrice;
        private String totalDuration;
        private int totalStops;
        private boolean selfTransfer;
        private String bookingToken;
        
        public List<AdvancedFlightSearchResponse> getSegments() { return segments; }
        public void setSegments(List<AdvancedFlightSearchResponse> segments) { this.segments = segments; }
        
        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
        
        public String getTotalDuration() { return totalDuration; }
        public void setTotalDuration(String totalDuration) { this.totalDuration = totalDuration; }
        
        public int getTotalStops() { return totalStops; }
        public void setTotalStops(int totalStops) { this.totalStops = totalStops; }
        
        public boolean isSelfTransfer() { return selfTransfer; }
        public void setSelfTransfer(boolean selfTransfer) { this.selfTransfer = selfTransfer; }
        
        public String getBookingToken() { return bookingToken; }
        public void setBookingToken(String bookingToken) { this.bookingToken = bookingToken; }
    }
    
    public MultiCitySearchResponse() {}
    
    public List<MultiCityRoute> getRoutes() { return routes; }
    public void setRoutes(List<MultiCityRoute> routes) { this.routes = routes; }
    
    public String getSearchId() { return searchId; }
    public void setSearchId(String searchId) { this.searchId = searchId; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}