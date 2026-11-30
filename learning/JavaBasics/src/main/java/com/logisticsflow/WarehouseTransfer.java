package com.logisticsflow;

public class WarehouseTransfer implements Trackable {

    private final String trackingNumber;
    private final String sourceWarehouse;
    private final String destinationWarehouse;

    public WarehouseTransfer(
            String trackingNumber,
            String sourceWarehouse,
            String destinationWarehouse
    ) {

        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Tracking number is required."
            );
        }

        if (sourceWarehouse == null || sourceWarehouse.isBlank()) {
            throw new IllegalArgumentException(
                    "Source warehouse is required."
            );
        }

        if (destinationWarehouse == null ||
                destinationWarehouse.isBlank()) {
            throw new IllegalArgumentException(
                    "Destination warehouse is required."
            );
        }

        if (sourceWarehouse.equals(destinationWarehouse)) {
            throw new IllegalArgumentException(
                    "Source and destination must be different."
            );
        }

        this.trackingNumber = trackingNumber;
        this.sourceWarehouse = sourceWarehouse;
        this.destinationWarehouse = destinationWarehouse;
    }

    @Override
    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getSourceWarehouse() {
        return sourceWarehouse;
    }

    public String getDestinationWarehouse() {
        return destinationWarehouse;
    }
}