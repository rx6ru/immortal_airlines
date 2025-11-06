package com.xyzstore.immortal_airlines.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * CONTROLLER LAYER: PageController
 *
 * Handles requests for HTML pages and serves the Thymeleaf templates.
 * This controller is separate from the REST API controllers.
 */
@Controller
public class PageController {

    /**
     * Serves the homepage
     */
    @GetMapping("/")
    public String home() {
        return "index";
    }

    /**
     * Serves the login page
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Serves the registration page
     */
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    /**
     * Serves the profile page
     */
    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    /**
     * Serves the bookings page
     */
    @GetMapping("/bookings")
    public String bookings() {
        return "bookings";
    }
}