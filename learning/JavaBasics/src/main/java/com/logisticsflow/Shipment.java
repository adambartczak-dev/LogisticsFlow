package com.logisticsflow;

public abstract class Shipment implements Trackable {

    private final String trackingNumber;

    protected Shipment(String trackingNumber) {

        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Tracking number is required."
            );
        }

        this.trackingNumber = trackingNumber;
    }

    @Override
    public String getTrackingNumber() {
        return trackingNumber;
    }

    public abstract int getDeliveryDays();
}