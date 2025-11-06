package com.xyzstore.immortal_airlines.dto;

import java.math.BigDecimal;
import java.util.List;

public class RoundTripSearchResponse {
    
    private List<AdvancedFlightSearchResponse> outboundFlights;
    private List<AdvancedFlightSearchResponse> returnFlights;
    private List<RoundTripCombination> combinations;
    private String searchId;
    private boolean success;
    private String errorMessage;
    
    public static class RoundTripCombination {
        private AdvancedFlightSearchResponse outboundFlight;
        private AdvancedFlightSearchResponse returnFlight;
        private BigDecimal totalPrice;
        private String totalDuration;
        private int totalStops;
        private boolean selfTransfer;
        private String bookingToken;
        
        public AdvancedFlightSearchResponse getOutboundFlight() { return outboundFlight; }
        public void setOutboundFlight(AdvancedFlightSearchResponse outboundFlight) { this.outboundFlight = outboundFlight; }
        
        public AdvancedFlightSearchResponse getReturnFlight() { return returnFlight; }
        public void setReturnFlight(AdvancedFlightSearchResponse returnFlight) { this.returnFlight = returnFlight; }
        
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
    
    public RoundTripSearchResponse() {}
    
    public List<AdvancedFlightSearchResponse> getOutboundFlights() { return outboundFlights; }
    public void setOutboundFlights(List<AdvancedFlightSearchResponse> outboundFlights) { this.outboundFlights = outboundFlights; }
    
    public List<AdvancedFlightSearchResponse> getReturnFlights() { return returnFlights; }
    public void setReturnFlights(List<AdvancedFlightSearchResponse> returnFlights) { this.returnFlights = returnFlights; }
    
    public List<RoundTripCombination> getCombinations() { return combinations; }
    public void setCombinations(List<RoundTripCombination> combinations) { this.combinations = combinations; }
    
    public String getSearchId() { return searchId; }
    public void setSearchId(String searchId) { this.searchId = searchId; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}