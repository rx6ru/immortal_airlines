package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.SeatClass;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PricingService {

    public BigDecimal calculatePrice(BigDecimal basePrice, SeatClass seatClass) {
        return switch (seatClass) {
            case FIRST_CLASS -> basePrice.multiply(BigDecimal.valueOf(2.5));
            case BUSINESS -> basePrice.multiply(BigDecimal.valueOf(1.5));
            default -> basePrice;
        };
    }
}
