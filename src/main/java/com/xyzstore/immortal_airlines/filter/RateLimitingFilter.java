package com.xyzstore.immortal_airlines.filter;

import com.xyzstore.immortal_airlines.service.RateLimitingService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    @Autowired
    private RateLimitingService rateLimitingService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String ipAddress = getClientIP(request);
        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        boolean isAllowed = true;

        // Apply specific rate limits based on endpoint
        if (requestUri.contains("/auth/login") && method.equals("POST")) {
            isAllowed = rateLimitingService.isLoginAllowed(ipAddress);
        } else if (requestUri.contains("/auth/register") && method.equals("POST")) {
            isAllowed = rateLimitingService.isRegistrationAllowed(ipAddress);
        } else if (requestUri.contains("/api/v1/reservations") && method.equals("POST")) {
            String userEmail = request.getRemoteUser(); // This will work for authenticated requests
            if (userEmail != null) {
                isAllowed = rateLimitingService.isBookingAllowed(userEmail);
            } else {
                isAllowed = rateLimitingService.isGeneralApiAllowed(ipAddress);
            }
        } else {
            // General API rate limit
            isAllowed = rateLimitingService.isGeneralApiAllowed(ipAddress);
        }

        if (!isAllowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("{\"error\":\"Rate limit exceeded\",\"message\":\"Too many requests. Please try again later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}