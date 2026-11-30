package com.logisticsflow;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WarehouseConcurrencyDemo {

    public static void main(String[] args)
            throws InventoryOperationException,
            InterruptedException,
            ExecutionException {

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            System.out.println("=== Concurrent reservations ===");

            Warehouse reservations = new Warehouse(
                    "Reservation warehouse",
                    100
            );

            reservations.registerProduct(
                    new Product("TS-001", "Temperature Sensor"),
                    100,
                    0
            );

            boolean[] result = runTogether(
                    executor,
                    () -> attempt(
                            "Order A",
                            () -> reservations.reserve("TS-001", 70)
                    ),
                    () -> attempt(
                            "Order B",
                            () -> reservations.reserve("TS-001", 70)
                    )
            );

            System.out.println(
                    "Reserved: " + reservations.getReserved()
            );

            System.out.println(
                    "Available: " +
                            reservations.getAvailableQuantity()
            );

            if (result[0] == result[1] ||
                    reservations.getReserved() != 70 ||
                    reservations.getAvailableQuantity() != 30) {

                throw new AssertionError(
                        "Reservation invariant violated."
                );
            }

            System.out.println();
            System.out.println("=== Concurrent receipts ===");

            Warehouse receipts = new Warehouse(
                    "Receipt warehouse",
                    100
            );

            receipts.registerProduct(
                    new Product("TS-001", "Temperature Sensor"),
                    0,
                    0
            );

            receipts.registerProduct(
                    new Product("EM-001", "Electric Motor"),
                    0,
                    0
            );

            result = runTogether(
                    executor,
                    () -> attempt(
                            "Receipt A",
                            () -> receipts.receive("TS-001", 60)
                    ),
                    () -> attempt(
                            "Receipt B",
                            () -> receipts.receive("EM-001", 60)
                    )
            );

            System.out.println(
                    "Stock: " + receipts.getStock()
            );

            System.out.println(
                    "Free capacity: " + receipts.getFreeCapacity()
            );

            if (result[0] == result[1] ||
                    receipts.getStock() != 60 ||
                    receipts.getFreeCapacity() != 40) {

                throw new AssertionError(
                        "Capacity invariant violated."
                );
            }

            System.out.println();
            System.out.println("Both scenarios passed.");
        }
    }

    private static boolean[] runTogether(
            ExecutorService executor,
            Callable<Boolean> first,
            Callable<Boolean> second
    ) throws InterruptedException, ExecutionException {

        CountDownLatch start = new CountDownLatch(1);

        Future<Boolean> firstResult = executor.submit(() -> {

            start.await();

            return first.call();
        });

        Future<Boolean> secondResult = executor.submit(() -> {

            start.await();

            return second.call();
        });

        start.countDown();

        return new boolean[] {
                firstResult.get(),
                secondResult.get()
        };
    }

    private static boolean attempt(
            String label,
            InventoryAction action
    ) {

        try {

            action.execute();

            System.out.println(label + ": success");

            return true;

        } catch (InventoryOperationException exception) {

            System.out.println(
                    label + ": " + exception.getMessage()
            );

            return false;
        }
    }

    @FunctionalInterface
    private interface InventoryAction {

        void execute() throws InventoryOperationException;
    }
}