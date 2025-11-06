package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Flight;
import com.xyzstore.immortal_airlines.model.FlightStatus;
import com.xyzstore.immortal_airlines.model.FlightStatusUpdate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightStatusUpdateRepository extends JpaRepository<FlightStatusUpdate, Long> {
    
    List<FlightStatusUpdate> findByFlightOrderByUpdatedAtDesc(Flight flight);
    
    Optional<FlightStatusUpdate> findTopByFlightOrderByUpdatedAtDesc(Flight flight);
    
    List<FlightStatusUpdate> findByFlightAndUpdatedAtAfterOrderByUpdatedAtDesc(Flight flight, LocalDateTime since);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.flight = :flight AND fsu.isSignificant = true ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findSignificantUpdatesByFlight(@Param("flight") Flight flight);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.flight.id = :flightId AND fsu.updatedAt >= :since ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findUpdatesByFlightIdSince(@Param("flightId") Long flightId, @Param("since") LocalDateTime since);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.status = :status AND fsu.updatedAt >= :since ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findUpdatesByStatusSince(@Param("status") FlightStatus status, @Param("since") LocalDateTime since);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.flight.origin = :departure AND fsu.updatedAt >= :since ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findUpdatesByDepartureAirportSince(@Param("departure") String departure, @Param("since") LocalDateTime since);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.flight.destination = :arrival AND fsu.updatedAt >= :since ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findUpdatesByArrivalAirportSince(@Param("arrival") String arrival, @Param("since") LocalDateTime since);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.isSignificant = true AND fsu.updatedAt >= :since ORDER BY fsu.updatedAt DESC")
    Page<FlightStatusUpdate> findSignificantUpdatesSince(@Param("since") LocalDateTime since, Pageable pageable);
    
    @Query("SELECT fsu FROM FlightStatusUpdate fsu WHERE fsu.flight.departureTime BETWEEN :startDate AND :endDate ORDER BY fsu.updatedAt DESC")
    List<FlightStatusUpdate> findUpdatesForFlightsDepartingBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Count flight status updates by status
     */
    Long countByStatus(FlightStatus status);

    Long countByFlight_OriginAndUpdatedAtAfter(String origin, LocalDateTime updatedAt);

    Long countByFlight_OriginAndStatusAndUpdatedAtAfter(String origin, FlightStatus status, LocalDateTime updatedAt);
}