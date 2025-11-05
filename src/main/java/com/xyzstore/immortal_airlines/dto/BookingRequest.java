package com.xyzstore.immortal_airlines.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookingRequest {
    
    @NotNull(message = "Seat ID is required")
    @Positive(message = "Seat ID must be a positive number")
    private Long seatId;

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }
}