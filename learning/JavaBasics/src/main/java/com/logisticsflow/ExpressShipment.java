package com.logisticsflow;

public class ExpressShipment extends Shipment {

    public ExpressShipment(String trackingNumber) {
        super(trackingNumber);
    }

    @Override
    public int getDeliveryDays() {
        return 1;
    }
}