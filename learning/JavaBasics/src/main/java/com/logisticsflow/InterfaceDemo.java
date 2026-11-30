package com.logisticsflow;

public class InterfaceDemo {

    public static void main(String[] args) {

        Trackable[] items = {
                new StandardShipment("STD-001"),
                new ExpressShipment("EXP-001"),
                new WarehouseTransfer(
                        "TR-001",
                        "Poznan Warehouse",
                        "Warsaw Warehouse"
                )
        };

        System.out.println("=== Tracking System ===");

        for (Trackable item : items) {
            printTrackingNumber(item);
        }
    }

    private static void printTrackingNumber(Trackable item) {

        System.out.println(
                "Tracking number: " + item.getTrackingNumber()
        );
    }
}