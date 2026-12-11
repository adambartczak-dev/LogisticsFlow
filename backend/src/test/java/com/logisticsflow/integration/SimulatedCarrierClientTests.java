package com.logisticsflow.integration;

import com.logisticsflow.model.ShipmentStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Simulated carrier client unit tests")
class SimulatedCarrierClientTests {

    private SimulatedCarrierClient carrierClient;

    @BeforeEach
    void setUp() {

        carrierClient = new SimulatedCarrierClient();
    }

    @Test
    void shouldReturnCarrierName() {

        assertEquals(
                "LogisticsFlow Demo Carrier",
                carrierClient.getCarrierName()
        );
    }

    @Test
    void shouldGenerateValidTrackingNumber() {

        String trackingNumber =
                carrierClient.createTrackingNumber();

        assertNotNull(trackingNumber);

        assertTrue(
                trackingNumber.startsWith("SIM-")
        );

        String uuidPart =
                trackingNumber.substring(4);

        UUID uuid = assertDoesNotThrow(
                () -> UUID.fromString(uuidPart)
        );

        assertEquals(
                uuid.toString(),
                uuidPart
        );

        assertEquals(
                40,
                trackingNumber.length()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "DISPATCHED, IN_TRANSIT",
            "IN_TRANSIT, DELIVERED",
            "DELIVERED, DELIVERED"
    })
    void shouldReturnCorrectNextStatus(
            ShipmentStatus currentStatus,
            ShipmentStatus expectedStatus
    ) {

        String trackingNumber =
                carrierClient.createTrackingNumber();

        ShipmentStatus actualStatus =
                carrierClient.getNextStatus(
                        trackingNumber,
                        currentStatus
                );

        assertEquals(
                expectedStatus,
                actualStatus
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"EXT-123"})
    void shouldRejectInvalidTrackingNumber(
            String trackingNumber
    ) {

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> carrierClient.getNextStatus(
                                trackingNumber,
                                ShipmentStatus.DISPATCHED
                        )

                );

        assertEquals(
                "Invalid simulated tracking number.",
                exception.getMessage()
        );
    }
}