package com.logisticsflow.integration;

import com.logisticsflow.model.ShipmentStatus;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SimulatedCarrierClient
        implements CarrierClient {

    @Override
    public String getCarrierName() {

        return "LogisticsFlow Demo Carrier";
    }

    @Override
    public String createTrackingNumber() {

        return "SIM-" + UUID.randomUUID();
    }

    @Override
    public ShipmentStatus getNextStatus(
            String trackingNumber,
            ShipmentStatus currentStatus
    ) {

        if (trackingNumber == null
                || !trackingNumber.startsWith("SIM-")) {

            throw new IllegalArgumentException(
                    "Invalid simulated tracking number."
            );
        }

        return switch (currentStatus) {

            case DISPATCHED ->
                    ShipmentStatus.IN_TRANSIT;

            case IN_TRANSIT ->
                    ShipmentStatus.DELIVERED;

            case DELIVERED ->
                    ShipmentStatus.DELIVERED;
        };
    }
}