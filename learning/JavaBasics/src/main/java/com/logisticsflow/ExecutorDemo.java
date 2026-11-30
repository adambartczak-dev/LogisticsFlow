package com.logisticsflow;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        List<Shipment> shipments = List.of(
                new StandardShipment("STD-001"),
                new ExpressShipment("EXP-001"),
                new StandardShipment("STD-002"),
                new ExpressShipment("EXP-002"),
                new StandardShipment("STD-003")
        );

        long startTime = System.nanoTime();

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            List<Future<String>> results =
                    new ArrayList<>();

            for (Shipment shipment : shipments) {

                Callable<String> task = () ->
                        processShipment(shipment);

                results.add(
                        executor.submit(task)
                );
            }

            System.out.println("All tasks submitted.");

            for (Future<String> result : results) {

                System.out.println(result.get());
            }
        }

        long elapsedTime =
                (System.nanoTime() - startTime) / 1_000_000;

        System.out.println(
                "Total processing time: " +
                        elapsedTime + " ms"
        );
    }

    private static String processShipment(Shipment shipment)
            throws InterruptedException {

        String threadName = Thread.currentThread().getName();

        System.out.println(
                threadName + " processing " +
                        shipment.getTrackingNumber()
        );

        Thread.sleep(1000);

        return "Completed: " +
                shipment.getTrackingNumber() +
                " | Delivery: " +
                shipment.getDeliveryDays() +
                " day(s)";
    }
}