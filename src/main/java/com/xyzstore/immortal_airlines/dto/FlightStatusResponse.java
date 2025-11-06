package com.xyzstore.immortal_airlines.dto;

import com.xyzstore.immortal_airlines.model.FlightStatus;
import com.xyzstore.immortal_airlines.model.FlightStatusUpdate;

import java.time.LocalDateTime;

public class FlightStatusResponse {
    
    private Long flightId;
    private String flightNumber;
    private FlightStatus status;
    private String statusDisplayName;
    private String gate;
    private String terminal;
    private LocalDateTime scheduledDeparture;
    private LocalDateTime scheduledArrival;
    private LocalDateTime estimatedDeparture;
    private LocalDateTime estimatedArrival;
    private LocalDateTime actualDeparture;
    private LocalDateTime actualArrival;
    private Integer delayMinutes;
    private String delayReason;
    private LocalDateTime lastUpdated;
    private String source;
    private Boolean isSignificant;
    
    public FlightStatusResponse() {}
    
    public FlightStatusResponse(FlightStatusUpdate statusUpdate) {
        this.flightId = statusUpdate.getFlight().getId();
        this.flightNumber = statusUpdate.getFlight().getFlightNumber();
        this.status = statusUpdate.getStatus();
        this.statusDisplayName = statusUpdate.getStatus().getDisplayName();
        this.gate = statusUpdate.getGate();
        this.terminal = statusUpdate.getTerminal();
        this.scheduledDeparture = statusUpdate.getFlight().getDepartureTime();
        this.scheduledArrival = statusUpdate.getFlight().getArrivalTime();
        this.estimatedDeparture = statusUpdate.getEstimatedDepartureTime();
        this.estimatedArrival = statusUpdate.getEstimatedArrivalTime();
        this.actualDeparture = statusUpdate.getActualDepartureTime();
        this.actualArrival = statusUpdate.getActualArrivalTime();
        this.delayMinutes = statusUpdate.getDelayMinutes();
        this.delayReason = statusUpdate.getDelayReason();
        this.lastUpdated = statusUpdate.getUpdatedAt();
        this.source = statusUpdate.getSource();
        this.isSignificant = statusUpdate.getIsSignificant();
    }
    
    // Getters and Setters
    public Long getFlightId() {
        return flightId;
    }
    
    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }
    
    public String getFlightNumber() {
        return flightNumber;
    }
    
    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    
    public FlightStatus getStatus() {
        return status;
    }
    
    public void setStatus(FlightStatus status) {
        this.status = status;
        this.statusDisplayName = status.getDisplayName();
    }
    
    public String getStatusDisplayName() {
        return statusDisplayName;
    }
    
    public void setStatusDisplayName(String statusDisplayName) {
        this.statusDisplayName = statusDisplayName;
    }
    
    public String getGate() {
        return gate;
    }
    
    public void setGate(String gate) {
        this.gate = gate;
    }
    
    public String getTerminal() {
        return terminal;
    }
    
    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }
    
    public LocalDateTime getScheduledDeparture() {
        return scheduledDeparture;
    }
    
    public void setScheduledDeparture(LocalDateTime scheduledDeparture) {
        this.scheduledDeparture = scheduledDeparture;
    }
    
    public LocalDateTime getScheduledArrival() {
        return scheduledArrival;
    }
    
    public void setScheduledArrival(LocalDateTime scheduledArrival) {
        this.scheduledArrival = scheduledArrival;
    }
    
    public LocalDateTime getEstimatedDeparture() {
        return estimatedDeparture;
    }
    
    public void setEstimatedDeparture(LocalDateTime estimatedDeparture) {
        this.estimatedDeparture = estimatedDeparture;
    }
    
    public LocalDateTime getEstimatedArrival() {
        return estimatedArrival;
    }
    
    public void setEstimatedArrival(LocalDateTime estimatedArrival) {
        this.estimatedArrival = estimatedArrival;
    }
    
    public LocalDateTime getActualDeparture() {
        return actualDeparture;
    }
    
    public void setActualDeparture(LocalDateTime actualDeparture) {
        this.actualDeparture = actualDeparture;
    }
    
    public LocalDateTime getActualArrival() {
        return actualArrival;
    }
    
    public void setActualArrival(LocalDateTime actualArrival) {
        this.actualArrival = actualArrival;
    }
    
    public Integer getDelayMinutes() {
        return delayMinutes;
    }
    
    public void setDelayMinutes(Integer delayMinutes) {
        this.delayMinutes = delayMinutes;
    }
    
    public String getDelayReason() {
        return delayReason;
    }
    
    public void setDelayReason(String delayReason) {
        this.delayReason = delayReason;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public String getSource() {
        return source;
    }
    
    public void setSource(String source) {
        this.source = source;
    }
    
    public Boolean getIsSignificant() {
        return isSignificant;
    }
    
    public void setIsSignificant(Boolean isSignificant) {
        this.isSignificant = isSignificant;
    }
}