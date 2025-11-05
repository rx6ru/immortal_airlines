package com.xyzstore.immortal_airlines.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * CORE ENTITY: User
 *
 * This entity represents a registered customer in the system, primarily used for authentication.
 * It holds credentials (hashed password) and role information.
 */
@Entity
@Table(name = "app_user") // Renamed to app_user to avoid conflict with potential reserved keywords
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email; // Used as the unique login username

    @Column(nullable = false)
    private String password; // Will store the BCrypt hashed password

    @Column(nullable = false)
    private String role; // e.g., "USER", "ADMIN"

    // --- Constructors ---

    public User() {
    }

    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // --- Getters and Setters (Standard for JPA) ---

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}