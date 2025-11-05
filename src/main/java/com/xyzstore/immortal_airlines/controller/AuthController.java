package com.xyzstore.immortal_airlines.controller;

import com.xyzstore.immortal_airlines.dto.AuthenticationRequest;
import com.xyzstore.immortal_airlines.dto.AuthenticationResponse;
import com.xyzstore.immortal_airlines.dto.RegisterRequest;
import com.xyzstore.immortal_airlines.service.AuthService;
import com.xyzstore.immortal_airlines.service.InputSanitizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

/**
 * CONTROLLER LAYER: AuthController
 *
 * Exposes public endpoints for user registration and login.
 */
@RestController
@RequestMapping("/auth") // Public access enabled in SecurityConfig
public class AuthController {

    private final AuthService authService;
    private final InputSanitizationService sanitizationService;

    public AuthController(AuthService authService, InputSanitizationService sanitizationService) {
        this.authService = authService;
        this.sanitizationService = sanitizationService;
    }

    /**
     * Endpoint: POST /auth/register
     * Allows a new user to sign up.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        // Sanitize input
        request.setEmail(sanitizationService.sanitizeEmail(request.getEmail()));
        request.setPassword(sanitizationService.sanitizeText(request.getPassword()));
        request.setRole(sanitizationService.sanitizeText(request.getRole()));
        
        return ResponseEntity.ok(authService.register(request));
    }

    /**
     * Endpoint: POST /auth/login
     * Allows an existing user to sign in and receive a JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @Valid @RequestBody AuthenticationRequest request
    ) {
        // Sanitize input
        request.setEmail(sanitizationService.sanitizeEmail(request.getEmail()));
        request.setPassword(sanitizationService.sanitizeText(request.getPassword()));
        
        return ResponseEntity.ok(authService.authenticate(request));
    }
}