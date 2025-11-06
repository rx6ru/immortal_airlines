package com.xyzstore.immortal_airlines.config;

import com.xyzstore.immortal_airlines.model.Role;
import com.xyzstore.immortal_airlines.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
@Order(value = 1)
public class DataInitializer {

    // CommandLineRunner runs immediately after the Spring context is initialized
    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            List<String> requiredRoles = List.of("ROLE_USER", "ROLE_ADMIN");

            for (String roleName : requiredRoles) {
                // Insert the role only if it does not already exist
                if (roleRepository.findByName(roleName).isEmpty()) {
                    Role newRole = new Role(roleName);
                    roleRepository.save(newRole);
                    System.out.println("--- Role created: " + roleName);
                }
            }
        };
    }
}