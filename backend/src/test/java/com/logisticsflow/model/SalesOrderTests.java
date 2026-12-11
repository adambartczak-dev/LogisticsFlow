package com.logisticsflow.model;

import com.logisticsflow.exception.BusinessConflictException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Sales order unit tests")
class SalesOrderTests {

    private static final Instant CREATED_AT =
            Instant.parse("2026-01-15T10:00:00Z");

    private Warehouse warehouse;

    private SalesOrder order;

    @BeforeEach
    void setUp() {

        warehouse = new Warehouse(
                "WH-001",
                "Poznan Warehouse",
                500
        );

        order = new SalesOrder(
                " SO-TEST-001 ",
                " Test Customer ",
                warehouse,
                CREATED_AT
        );
    }

    @Test
    void shouldCreateOrderWithReservedStatus() {

        assertAll(

                () -> assertEquals(
                        OrderStatus.RESERVED,
                        order.getStatus()
                ),

                () -> assertEquals(
                        "SO-TEST-001",
                        order.getOrderNumber()
                ),

                () -> assertEquals(
                        "Test Customer",
                        order.getCustomerName()
                ),

                () -> assertSame(
                        warehouse,
                        order.getWarehouse()
                ),

                () -> assertEquals(
                        CREATED_AT,
                        order.getCreatedAt()
                ),

                () -> assertTrue(
                        order.getItems().isEmpty()
                )

        );
    }

    @Test
    void shouldCancelReservedOrder() {

        order.cancel();

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectRepeatedCancellation() {

        order.cancel();

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        order::cancel

                );

        assertEquals(
                "Only reserved orders can be cancelled.",
                exception.getMessage()
        );

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectShipmentOfEmptyOrder() {

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        order::markShipped

                );

        assertEquals(
                "An empty order cannot be shipped.",
                exception.getMessage()
        );

        assertEquals(
                OrderStatus.RESERVED,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectShipmentOfCancelledOrder() {

        order.cancel();

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        order::markShipped

                );

        assertEquals(
                "Only reserved orders can be shipped.",
                exception.getMessage()
        );

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );
    }

    @Test
    void shouldRejectProductWithoutIdentifier() {

        Product product = new Product(
                "TS-001",
                "Temperature Sensor"
        );

        assertNull(product.getId());

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> order.addItem(product, 10)

                );

        assertEquals(
                "Existing product is required.",
                exception.getMessage()
        );

        assertTrue(order.getItems().isEmpty());
    }
}