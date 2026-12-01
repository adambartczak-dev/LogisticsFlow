package com.logisticsflow.repository;

import com.logisticsflow.model.InventoryItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository
        extends JpaRepository<InventoryItem, Long> {

    @Query("""
            SELECT i
            FROM InventoryItem i
            JOIN FETCH i.warehouse
            JOIN FETCH i.product
            ORDER BY i.warehouse.id, i.product.id
            """)
    List<InventoryItem> findAllWithDetails();

    @Query("""
            SELECT i
            FROM InventoryItem i
            JOIN FETCH i.warehouse
            JOIN FETCH i.product
            WHERE i.warehouse.id = :warehouseId
            ORDER BY i.product.id
            """)
    List<InventoryItem> findByWarehouseIdWithDetails(
            @Param("warehouseId") Long warehouseId
    );

    @Query("""
            SELECT COALESCE(SUM(i.stock), 0L)
            FROM InventoryItem i
            WHERE i.warehouse.id = :warehouseId
            """)
    long getTotalStockByWarehouseId(
            @Param("warehouseId") Long warehouseId
    );

    Optional<InventoryItem> findByWarehouse_IdAndProduct_Id(
            Long warehouseId,
            Long productId
    );
}