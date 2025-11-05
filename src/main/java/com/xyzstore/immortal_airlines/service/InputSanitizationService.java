package com.xyzstore.immortal_airlines.service;

import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;
import org.springframework.stereotype.Service;

@Service
public class InputSanitizationService {

    private final PolicyFactory policy;

    public InputSanitizationService() {
        // Allow basic formatting but block dangerous content
        this.policy = Sanitizers.FORMATTING.and(Sanitizers.LINKS);
    }

    public String sanitizeHtml(String input) {
        if (input == null) {
            return null;
        }
        return policy.sanitize(input);
    }

    public String sanitizeText(String input) {
        if (input == null) {
            return null;
        }
        // Remove any HTML tags and escape special characters
        return input.replaceAll("<[^>]*>", "")
                   .replaceAll("&", "&amp;")
                   .replaceAll("<", "&lt;")
                   .replaceAll(">", "&gt;")
                   .replaceAll("\"", "&quot;")
                   .replaceAll("'", "&#x27;");
    }

    public String sanitizeEmail(String input) {
        if (input == null) {
            return null;
        }
        // Basic email validation and sanitization
        String sanitized = input.trim().toLowerCase();
        if (!sanitized.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return sanitized;
    }

    public String sanitizeFlightNumber(String input) {
        if (input == null) {
            return null;
        }
        // Flight numbers typically follow pattern: XX1234 or XXX1234
        String sanitized = input.trim().toUpperCase();
        if (!sanitized.matches("^[A-Z]{2,3}[0-9]{1,4}$")) {
            throw new IllegalArgumentException("Invalid flight number format");
        }
        return sanitized;
    }

    public String sanitizeAirportCode(String input) {
        if (input == null) {
            return null;
        }
        // Airport codes are 3 letters
        String sanitized = input.trim().toUpperCase();
        if (!sanitized.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException("Invalid airport code format");
        }
        return sanitized;
    }
}