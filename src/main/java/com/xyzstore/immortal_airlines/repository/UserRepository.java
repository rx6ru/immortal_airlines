package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * REPOSITORY LAYER: UserRepository
 *
 * Handles database operations for the User entity.
 * JpaRepository provides basic CRUD operations.
 */
@Repository // Marks the interface as a Spring Data repository
public interface UserRepository extends JpaRepository<AppUser, Long> {

    /**
     * Custom Query Method: Finds a User by their email.
     * Spring Data JPA automatically implements this based on the method name.
     */
    Optional<AppUser> findByEmail(String email);
}