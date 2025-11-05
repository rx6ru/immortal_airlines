package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
}
