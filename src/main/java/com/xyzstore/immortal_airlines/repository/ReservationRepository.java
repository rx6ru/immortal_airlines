package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * REPOSITORY LAYER: ReservationRepository
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Custom Query Method: Finds all reservations for a specific user ID.
     * Spring Data JPA handles the JOIN and filtering automatically.
     */
    List<Reservation> findByUserId(Long userId);

    List<Reservation> findBySeatFlightId(Long flightId);

    List<Reservation> findBySeat_Flight_Id(Long flightId);
}