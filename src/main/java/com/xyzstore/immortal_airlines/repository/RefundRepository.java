package com.xyzstore.immortal_airlines.repository;

import com.xyzstore.immortal_airlines.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {
}
