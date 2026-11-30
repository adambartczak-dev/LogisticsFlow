package com.logisticsflow;

import java.util.List;
import java.util.Optional;

public class GenericDemo {

    public static void main(String[] args) {

        System.out.println("=== Generic classes ===");

        StorageSlot<Product> productSlot = new StorageSlot<>(
                new Product("TS-001", "Temperature Sensor")
        );

        StorageSlot<Shipment> shipmentSlot = new StorageSlot<>(
                new ExpressShipment("EXP-001")
        );

        StorageSlot<Integer> quantitySlot = new StorageSlot<>(100);

        Product product = productSlot.getItem();
        Shipment shipment = shipmentSlot.getItem();
        int quantity = quantitySlot.getItem();

        System.out.println("Product: " + product.getName());

        System.out.println(
                "Shipment: " + shipment.getTrackingNumber()
        );

        System.out.println("Quantity: " + quantity);

        System.out.println();
        System.out.println("=== Generic methods and Optional ===");

        List<ExpressShipment> expressShipments = List.of(
                new ExpressShipment("EXP-101"),
                new ExpressShipment("EXP-102"),
                new ExpressShipment("EXP-103")
        );

        Optional<ExpressShipment> foundShipment =
                findByTrackingNumber(
                        expressShipments,
                        "EXP-102"
                );

        foundShipment.ifPresentOrElse(
                item -> {
                    System.out.println(
                            "Found shipment: " +
                                    item.getTrackingNumber()
                    );

                    System.out.println(
                            "Delivery days: " +
                                    item.getDeliveryDays()
                    );
                },
                () -> System.out.println("Shipment not found.")
        );

        List<WarehouseTransfer> transfers = List.of(
                new WarehouseTransfer(
                        "TR-001",
                        "Poznan Warehouse",
                        "Warsaw Warehouse"
                ),
                new WarehouseTransfer(
                        "TR-002",
                        "Warsaw Warehouse",
                        "Gdansk Warehouse"
                )
        );

        Optional<WarehouseTransfer> foundTransfer =
                findByTrackingNumber(
                        transfers,
                        "TR-002"
                );

        foundTransfer.ifPresentOrElse(
                item -> {
                    System.out.println(
                            "Found transfer: " +
                                    item.getTrackingNumber()
                    );

                    System.out.println(
                            "Source: " +
                                    item.getSourceWarehouse()
                    );

                    System.out.println(
                            "Destination: " +
                                    item.getDestinationWarehouse()
                    );
                },
                () -> System.out.println("Transfer not found.")
        );

        String missingShipment = findByTrackingNumber(
                expressShipments,
                "EXP-999"
        )
                .map(Shipment::getTrackingNumber)
                .orElse("Shipment not found.");

        System.out.println(missingShipment);
    }

    private static <T extends Trackable>
    Optional<T> findByTrackingNumber(
            List<T> items,
            String trackingNumber
    ) {

        return items.stream()
                .filter(
                        item -> item.getTrackingNumber()
                                .equals(trackingNumber)
                )
                .findFirst();
    }
}