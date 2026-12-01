package com.logisticsflow.repository;

import com.logisticsflow.model.Shipment;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository
        extends JpaRepository<Shipment, Long> {

    @EntityGraph(
            attributePaths = {
                    "salesOrder",
                    "salesOrder.warehouse"
            }
    )
    List<Shipment> findAllByOrderByIdDesc();

    @Override
    @EntityGraph(
            attributePaths = {
                    "salesOrder",
                    "salesOrder.warehouse"
            }
    )
    Optional<Shipment> findById(Long id);

    @EntityGraph(
            attributePaths = {
                    "salesOrder",
                    "salesOrder.warehouse"
            }
    )
    Optional<Shipment> findByTrackingNumber(
            String trackingNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM Shipment s
            WHERE s.id = :id
            """)
    Optional<Shipment> findByIdForUpdate(
            @Param("id") Long id
    );
}