package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.AppUser;
import com.xyzstore.immortal_airlines.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors; // NEW IMPORT: To handle the Set<Role> mapping

/**
 * Implements Spring Security's UserDetailsService interface.
 * Loads user-specific data (by email/username) from the UserRepository.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Locates the user based on the username (email).
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find the custom User entity by email
        AppUser user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

        // --- CRITICAL FIX START: Map Set<Role> to Collection<GrantedAuthority> ---

        // 1. Get the Set<Role> using user.getRoles()
        // 2. Map each Role object's name to a SimpleGrantedAuthority
        //    (Assuming Role names like "ROLE_USER" are stored in the database)
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(), // Hashed password
                user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toList())
        );

        // --- CRITICAL FIX END ---
    }
}