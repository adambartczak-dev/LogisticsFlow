package com.logisticsflow.model;

import com.logisticsflow.exception.BusinessConflictException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Inventory item unit tests")
class InventoryItemTests {

    private Warehouse warehouse;

    private Product product;

    private InventoryItem inventory;

    @BeforeEach
    void setUp() {

        warehouse = new Warehouse(
                "WH-001",
                "Poznan Warehouse",
                500
        );

        product = new Product(
                "TS-001",
                "Temperature Sensor"
        );

        inventory = new InventoryItem(
                warehouse,
                product,
                200,
                40
        );
    }

    @AfterEach
    void verifyInventoryInvariants() {

        assertAll(

                () -> assertTrue(
                        inventory.getStock() >= 0
                ),

                () -> assertTrue(
                        inventory.getReserved() >= 0
                ),

                () -> assertTrue(

                        inventory.getReserved()
                                <= inventory.getStock()

                ),

                () -> assertEquals(

                        inventory.getStock()
                                - inventory.getReserved(),

                        inventory.getAvailableQuantity()

                )

        );
    }

    @Test
    void shouldCreateInventoryWithCorrectInitialState() {

        assertInventory(200, 40, 160);

        assertSame(
                warehouse,
                inventory.getWarehouse()
        );

        assertSame(
                product,
                inventory.getProduct()
        );
    }

    @Test
    void shouldReceiveStock() {

        inventory.receive(20);

        assertInventory(220, 40, 180);
    }

    @Test
    void shouldIssueAllAvailableStock() {

        inventory.issue(160);

        assertInventory(40, 40, 0);
    }

    @Test
    void shouldReserveAllAvailableStock() {

        inventory.reserve(160);

        assertInventory(200, 200, 0);
    }

    @Test
    void shouldReleaseAllReservedStock() {

        inventory.releaseReservation(40);

        assertInventory(200, 0, 200);
    }

    @Test
    void shouldShipReservedStock() {

        inventory.shipReserved(40);

        assertInventory(160, 0, 160);
    }

    @Test
    void shouldHandleCompleteInventoryWorkflow() {

        inventory.receive(20);

        assertInventory(220, 40, 180);

        inventory.issue(5);

        assertInventory(215, 40, 175);

        inventory.reserve(15);

        assertInventory(215, 55, 160);

        inventory.releaseReservation(5);

        assertInventory(215, 50, 165);

        inventory.shipReserved(10);

        assertInventory(205, 40, 165);
    }

    @Test
    void shouldPreventIntegerOverflow() {

        InventoryItem fullInventory =
                new InventoryItem(
                        warehouse,
                        product,
                        Integer.MAX_VALUE,
                        0
                );

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> fullInventory.receive(1)

                );

        assertEquals(
                "Maximum stock quantity exceeded.",
                exception.getMessage()
        );

        assertEquals(
                Integer.MAX_VALUE,
                fullInventory.getStock()
        );
    }

    @Test
    void shouldRejectIssueAboveAvailableStock() {

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> inventory.issue(161)

                );

        assertEquals(
                "Insufficient available stock.",
                exception.getMessage()
        );

        assertInventory(200, 40, 160);
    }

    @Test
    void shouldRejectReservationAboveAvailableStock() {

        assertThrows(

                BusinessConflictException.class,

                () -> inventory.reserve(161)

        );

        assertInventory(200, 40, 160);
    }

    @Test
    void shouldRejectReleaseAboveReservedStock() {

        assertThrows(

                BusinessConflictException.class,

                () -> inventory.releaseReservation(41)

        );

        assertInventory(200, 40, 160);
    }

    @Test
    void shouldRejectShipmentAboveReservedStock() {

        assertThrows(

                BusinessConflictException.class,

                () -> inventory.shipReserved(41)

        );

        assertInventory(200, 40, 160);
    }

    @ParameterizedTest
    @ValueSource(ints = {
            0,
            -1,
            Integer.MIN_VALUE
    })
    void shouldRejectNonPositiveQuantities(int quantity) {

        assertAll(

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventory.receive(quantity)

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventory.issue(quantity)

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventory.reserve(quantity)

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventory.releaseReservation(quantity)

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventory.shipReserved(quantity)

                )

        );

        assertInventory(200, 40, 160);
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 0",
            "100, -1",
            "100, 101",
            "0, 1"
    })
    void shouldRejectInvalidInitialInventory(
            int stock,
            int reserved
    ) {

        assertThrows(

                IllegalArgumentException.class,

                () -> new InventoryItem(
                        warehouse,
                        product,
                        stock,
                        reserved
                )

        );
    }

    private void assertInventory(
            int expectedStock,
            int expectedReserved,
            int expectedAvailable
    ) {

        assertAll(

                () -> assertEquals(
                        expectedStock,
                        inventory.getStock(),
                        "Incorrect stock"
                ),

                () -> assertEquals(
                        expectedReserved,
                        inventory.getReserved(),
                        "Incorrect reserved quantity"
                ),

                () -> assertEquals(
                        expectedAvailable,
                        inventory.getAvailableQuantity(),
                        "Incorrect available quantity"
                )

        );
    }
}