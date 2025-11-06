package com.xyzstore.immortal_airlines.model;

public enum FlightStatus {
    SCHEDULED("Scheduled"),
    ON_TIME("On Time"),
    BOARDING("Boarding"),
    DEPARTED("Departed"),
    IN_FLIGHT("In Flight"),
    ARRIVED("Arrived"),
    CANCELLED("Cancelled"),
    DELAYED("Delayed"),
    DIVERTED("Diverted"),
    UNKNOWN("Unknown");

    private final String displayName;

    FlightStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static FlightStatus fromString(String status) {
        if (status == null) return UNKNOWN;
        try {
            return FlightStatus.valueOf(status.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
