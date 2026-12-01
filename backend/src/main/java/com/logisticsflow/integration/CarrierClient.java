package com.logisticsflow.integration;

import com.logisticsflow.model.ShipmentStatus;

public interface CarrierClient {

    String getCarrierName();

    String createTrackingNumber();

    ShipmentStatus getNextStatus(
            String trackingNumber,
            ShipmentStatus currentStatus
    );
}