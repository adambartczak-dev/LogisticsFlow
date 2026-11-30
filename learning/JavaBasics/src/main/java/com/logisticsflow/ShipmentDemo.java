package com.logisticsflow;

public class ShipmentDemo {

    public static void main(String[] args) {

        Shipment[] shipments = {
                new StandardShipment("STD-001"),
                new ExpressShipment("EXP-001"),
                new StandardShipment("STD-002"),
                new ExpressShipment("EXP-002")
        };

        System.out.println("=== Shipment Management ===");

        for (Shipment shipment : shipments) {

            printShipment(shipment);
        }
    }

    private static void printShipment(Shipment shipment) {

        System.out.println();

        System.out.println(
                "Tracking number: " + shipment.getTrackingNumber()
        );

        System.out.println(
                "Delivery time: " + shipment.getDeliveryDays() + " day(s)"
        );

        System.out.println("--------------------");
    }
}