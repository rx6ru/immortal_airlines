package com.xyzstore.immortal_airlines.dto;

import com.xyzstore.immortal_airlines.model.FlightStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateFlightStatusRequest {

    @NotNull(message = "Flight status is required")
    private FlightStatus status;

    public FlightStatus getStatus() {
        return status;
    }

    public void setStatus(FlightStatus status) {
        this.status = status;
    }
}
