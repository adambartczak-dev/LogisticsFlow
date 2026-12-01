package com.logisticsflow.repository;

import com.logisticsflow.dto.WarehouseSummaryDto;
import com.logisticsflow.model.Warehouse;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WarehouseRepository
        extends JpaRepository<Warehouse, Long> {

    Optional<Warehouse> findByCode(String code);

    List<Warehouse> findByCapacityGreaterThanEqualOrderByIdAsc(
            int capacity
    );

    @Query("""
            SELECT new com.logisticsflow.dto.WarehouseSummaryDto(
                COUNT(w),
                COALESCE(SUM(w.capacity), 0L)
            )
            FROM Warehouse w
            """)
    WarehouseSummaryDto getSummary();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w
            FROM Warehouse w
            WHERE w.id = :id
            """)
    Optional<Warehouse> findByIdForUpdate(
            @Param("id") Long id
    );
}