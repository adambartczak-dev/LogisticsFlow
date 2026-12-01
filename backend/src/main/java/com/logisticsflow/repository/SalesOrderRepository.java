package com.logisticsflow.repository;

import com.logisticsflow.model.SalesOrder;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrder, Long> {

    boolean existsByOrderNumber(
            String orderNumber
    );

    @EntityGraph(
            attributePaths = {
                    "warehouse",
                    "items",
                    "items.product"
            }
    )
    List<SalesOrder> findAllByOrderByIdDesc();

    @Override
    @EntityGraph(
            attributePaths = {
                    "warehouse",
                    "items",
                    "items.product"
            }
    )
    Optional<SalesOrder> findById(Long id);

    @Query("""
            SELECT o.warehouse.id
            FROM SalesOrder o
            WHERE o.id = :id
            """)
    Optional<Long> findWarehouseIdByOrderId(
            @Param("id") Long id
    );
}