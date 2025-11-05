package com.xyzstore.immortal_airlines.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * LEARNING POINT: The Controller Layer
 * * Purpose: This class handles incoming HTTP requests and structures the response. It acts as
 * the interface between the web client and our backend application.
 * * @RestController: Marks this class as a Controller where all methods return data directly
 * (typically JSON) instead of forwarding to a view page.
 * * @RequestMapping("/api/v1/status"): Defines the base URL path for all methods in this
 * controller. Using "/api/v1/" is critical for API versioning and professional practice.
 */
@RestController
@RequestMapping("/api/v1/status")
public class StatusController {

    /**
     * Handles GET requests to the root path of this controller (i.e., /api/v1/status).
     * It serves as a health check to confirm the server is operational.
     */
    @GetMapping
    public ResponseEntity<Map<String, String>> getApplicationStatus() {

        // Constructs a simple Map object containing operational information.
        Map<String, String> status = Map.of(
                "status", "UP",
                "message", "Immortal Airlines Backend Operational",
                "javaVersion", System.getProperty("java.version"),
                "apiVersion", "v1.0-MVP"
        );

        // ResponseEntity.ok() returns the map with an HTTP status code of 200 (OK).
        return ResponseEntity.ok(status);
    }
}
