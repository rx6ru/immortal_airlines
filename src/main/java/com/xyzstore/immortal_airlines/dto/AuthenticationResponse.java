package com.xyzstore.immortal_airlines.dto;

/**
 * DTO: Used for the response body upon successful registration or login.
 */
public class AuthenticationResponse {
    private String token;

    public AuthenticationResponse(String token) {
        this.token = token;
    }

    // Standard Getter and Setter

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}