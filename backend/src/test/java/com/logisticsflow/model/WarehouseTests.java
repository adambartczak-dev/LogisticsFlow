package com.logisticsflow.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Warehouse unit tests")
class WarehouseTests {

    @Test
    void shouldCreateWarehouseWithNormalizedValues() {

        // Arrange and Act

        Warehouse warehouse = new Warehouse(
                " WH-001 ",
                " Poznan Warehouse ",
                500
        );

        // Assert

        assertAll(

                () -> assertEquals(
                        "WH-001",
                        warehouse.getCode()
                ),

                () -> assertEquals(
                        "Poznan Warehouse",
                        warehouse.getName()
                ),

                () -> assertEquals(
                        500,
                        warehouse.getCapacity()
                ),

                () -> assertNull(warehouse.getId())

        );
    }

    @Test
    void shouldUpdateWarehouseDetails() {

        // Arrange

        Warehouse warehouse = new Warehouse(
                "WH-001",
                "Poznan Warehouse",
                500
        );

        // Act

        warehouse.updateDetails(
                " Updated Warehouse ",
                1000
        );

        // Assert

        assertAll(

                () -> assertEquals(
                        "WH-001",
                        warehouse.getCode()
                ),

                () -> assertEquals(
                        "Updated Warehouse",
                        warehouse.getName()
                ),

                () -> assertEquals(
                        1000,
                        warehouse.getCapacity()
                )

        );
    }

    @Test
    void shouldPreserveStateAfterInvalidUpdate() {

        Warehouse warehouse = new Warehouse(
                "WH-001",
                "Poznan Warehouse",
                500
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> warehouse.updateDetails(
                        "New Warehouse",
                        0
                )
        );

        assertAll(

                () -> assertEquals(
                        "Poznan Warehouse",
                        warehouse.getName()
                ),

                () -> assertEquals(
                        500,
                        warehouse.getCapacity()
                )

        );
    }

    @ParameterizedTest
    @ValueSource(ints = {
            0,
            -1,
            Integer.MIN_VALUE
    })
    void shouldRejectInvalidCapacity(int capacity) {

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> new Warehouse(
                                "WH-001",
                                "Poznan Warehouse",
                                capacity
                        )

                );

        assertEquals(
                "Warehouse capacity must be positive.",
                exception.getMessage()
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectMissingWarehouseCode(String code) {

        assertThrows(

                IllegalArgumentException.class,

                () -> new Warehouse(
                        code,
                        "Poznan Warehouse",
                        500
                )

        );
    }

    @Test
    void shouldValidateTextLengthBoundaries() {

        String maximumCode = "C".repeat(50);

        String maximumName = "N".repeat(150);

        Warehouse warehouse = assertDoesNotThrow(

                () -> new Warehouse(
                        maximumCode,
                        maximumName,
                        1
                )

        );

        assertAll(

                () -> assertEquals(
                        50,
                        warehouse.getCode().length()
                ),

                () -> assertEquals(
                        150,
                        warehouse.getName().length()
                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> new Warehouse(
                                "C".repeat(51),
                                "Warehouse",
                                1
                        )

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> new Warehouse(
                                "WH-001",
                                "N".repeat(151),
                                1
                        )

                )

        );
    }
}