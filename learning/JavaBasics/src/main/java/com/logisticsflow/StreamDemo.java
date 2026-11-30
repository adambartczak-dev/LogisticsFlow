package com.logisticsflow;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamDemo {

    public static void main(String[] args) {

        List<Shipment> shipments = List.of(
                new StandardShipment("STD-001"),
                new ExpressShipment("EXP-001"),
                new StandardShipment("STD-002"),
                new ExpressShipment("EXP-002"),
                new StandardShipment("STD-003")
        );

        System.out.println("=== Filtering ===");

        List<Shipment> expressShipments = shipments.stream()
                .filter(
                        shipment -> shipment.getDeliveryDays() == 1
                )
                .toList();

        expressShipments.forEach(
                shipment -> System.out.println(
                        shipment.getTrackingNumber()
                )
        );

        System.out.println();
        System.out.println("=== Mapping ===");

        List<String> trackingNumbers = shipments.stream()
                .map(Shipment::getTrackingNumber)
                .toList();

        trackingNumbers.forEach(System.out::println);

        System.out.println();
        System.out.println("=== Sorting ===");

        shipments.stream()
                .sorted(
                        Comparator.comparingInt(
                                Shipment::getDeliveryDays
                        )
                )
                .forEach(
                        shipment -> System.out.println(
                                shipment.getTrackingNumber() +
                                        " - " +
                                        shipment.getDeliveryDays() +
                                        " day(s)"
                        )
                );

        System.out.println();
        System.out.println("=== Counting ===");

        long expressCount = shipments.stream()
                .filter(
                        shipment -> shipment.getDeliveryDays() == 1
                )
                .count();

        System.out.println(
                "Express shipments: " + expressCount
        );

        System.out.println();
        System.out.println("=== Matching ===");

        boolean hasExpressShipment = shipments.stream()
                .anyMatch(
                        shipment -> shipment.getDeliveryDays() == 1
                );

        System.out.println(
                "Has express shipment: " + hasExpressShipment
        );

        System.out.println();
        System.out.println("=== Grouping ===");

        Map<Integer, Long> groupedShipments = shipments.stream()
                .collect(
                        Collectors.groupingBy(
                                Shipment::getDeliveryDays,
                                Collectors.counting()
                        )
                );

        groupedShipments.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(
                        entry -> System.out.println(
                                entry.getKey() +
                                        " day(s): " +
                                        entry.getValue() +
                                        " shipment(s)"
                        )
                );
    }
}