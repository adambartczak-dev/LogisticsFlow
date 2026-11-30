package com.logisticsflow;

public class StandardShipment extends Shipment {

    public StandardShipment(String trackingNumber) {
        super(trackingNumber);
    }

    @Override
    public int getDeliveryDays() {
        return 3;
    }
}