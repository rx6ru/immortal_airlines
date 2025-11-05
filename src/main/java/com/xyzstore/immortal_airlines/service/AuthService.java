package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.dto.AuthenticationRequest;
import com.xyzstore.immortal_airlines.dto.AuthenticationResponse;
import com.xyzstore.immortal_airlines.dto.RegisterRequest;
import com.xyzstore.immortal_airlines.model.AppUser;
import com.xyzstore.immortal_airlines.model.Role; // NEW IMPORT
import com.xyzstore.immortal_airlines.repository.RoleRepository; // NEW IMPORT
import com.xyzstore.immortal_airlines.repository.UserRepository;
import com.xyzstore.immortal_airlines.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Recommended for findByEmail
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections; // NEW IMPORT: Utility to create a single-element set
import java.util.Set; // NEW IMPORT

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository; // NEW FIELD
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository, // ADDED TO CONSTRUCTOR
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository; // INITIALIZED
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    public AuthenticationResponse register(RegisterRequest request) {

        // --- CRITICAL FIX START ---

        // 1. Determine the role name (Always default to "ROLE_USER" for public registration)
        final String DEFAULT_ROLE_NAME = "ROLE_USER";

        // 2. Fetch the Role object from the database (RoleRepository needed for this)
        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE_NAME)
                .orElseThrow(() -> new IllegalStateException("Default role 'ROLE_USER' not found. Data initialization failed."));

        // 3. Create the Set<Role> expected by the AppUser constructor
        Set<Role> roles = Collections.singleton(defaultRole);

        // 4. Create the AppUser object using the new constructor signature
        var user = new AppUser(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                roles // PASSING Set<Role> INSTEAD OF String
        );

        // --- CRITICAL FIX END ---

        userRepository.save(user);

        // Note: You must update UserDetailsImpl to correctly extract roles from Set<Role>
        String jwtToken = jwtUtil.generateToken(new UserDetailsImpl(user));

        return new AuthenticationResponse(jwtToken);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        AppUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

        // Note: You must update UserDetailsImpl to correctly extract roles from Set<Role>
        String jwtToken = jwtUtil.generateToken(new UserDetailsImpl(user));

        return new AuthenticationResponse(jwtToken);
    }
}