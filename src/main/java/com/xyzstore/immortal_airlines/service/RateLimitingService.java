package com.xyzstore.immortal_airlines.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitingService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public Bucket createNewBucket(String key, int capacity, Duration refillPeriod, int refillTokens) {
        Bandwidth limit = Bandwidth.classic(capacity, Refill.intervally(refillTokens, refillPeriod));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    public boolean isAllowed(String key, int capacity, Duration refillPeriod, int refillTokens) {
        return buckets.computeIfAbsent(key, k -> createNewBucket(k, capacity, refillPeriod, refillTokens))
                .tryConsume(1);
    }

    public boolean isLoginAllowed(String ipAddress) {
        return isAllowed("login:" + ipAddress, 5, Duration.ofMinutes(15), 5);
    }

    public boolean isRegistrationAllowed(String ipAddress) {
        return isAllowed("register:" + ipAddress, 3, Duration.ofHours(1), 3);
    }

    public boolean isBookingAllowed(String userEmail) {
        return isAllowed("booking:" + userEmail, 10, Duration.ofMinutes(5), 10);
    }

    public boolean isGeneralApiAllowed(String ipAddress) {
        return isAllowed("api:" + ipAddress, 100, Duration.ofMinutes(1), 100);
    }
}