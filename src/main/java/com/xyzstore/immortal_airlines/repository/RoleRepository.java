package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Crucial method for finding roles during registration/login processing
    Optional<Role> findByName(String name);
}