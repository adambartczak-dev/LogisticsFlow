package com.logisticsflow;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== LogisticsFlow ===");

        try (Scanner scanner = new Scanner(System.in)) {

            Warehouse warehouse = createWarehouse();

            boolean running = true;

            while (running) {

                printMenu();

                int choice = readInt(
                        scanner,
                        "Choose an option: "
                );

                try {

                    switch (choice) {

                        case 1 -> printWarehouseStatus(warehouse);

                        case 2 -> {

                            String sku = readText(
                                    scanner,
                                    "Enter product SKU: "
                            );

                            int quantity = readInt(
                                    scanner,
                                    "Enter received quantity: "
                            );

                            warehouse.receive(sku, quantity);

                            System.out.println(
                                    "Products received successfully."
                            );
                        }

                        case 3 -> {

                            String sku = readText(
                                    scanner,
                                    "Enter product SKU: "
                            );

                            int quantity = readInt(
                                    scanner,
                                    "Enter reservation quantity: "
                            );

                            warehouse.reserve(sku, quantity);

                            System.out.println(
                                    "Reservation successful."
                            );
                        }

                        case 4 -> {

                            String sku = readText(
                                    scanner,
                                    "Enter product SKU: "
                            );

                            int quantity = readInt(
                                    scanner,
                                    "Enter quantity to cancel: "
                            );

                            warehouse.cancelReservation(
                                    sku,
                                    quantity
                            );

                            System.out.println(
                                    "Reservation cancelled successfully."
                            );
                        }

                        case 5 -> {

                            String sku = readText(
                                    scanner,
                                    "Enter product SKU: "
                            );

                            int quantity = readInt(
                                    scanner,
                                    "Enter shipment quantity: "
                            );

                            warehouse.ship(sku, quantity);

                            System.out.println(
                                    "Products shipped successfully."
                            );
                        }

                        case 6 -> registerProduct(
                                scanner,
                                warehouse
                        );

                        case 7 -> findProduct(
                                scanner,
                                warehouse
                        );

                        case 0 -> {

                            running = false;

                            System.out.println(
                                    "Application closed."
                            );
                        }

                        default -> System.out.println(
                                "Invalid option."
                        );
                    }

                } catch (InventoryOperationException exception) {

                    System.out.println(
                            "Operation failed: " +
                                    exception.getMessage()
                    );
                }
            }

        } catch (InventoryOperationException exception) {

            System.out.println(
                    "Warehouse initialization failed: " +
                            exception.getMessage()
            );

        } catch (NoSuchElementException exception) {

            System.out.println("Input closed.");
        }
    }

    private static Warehouse createWarehouse()
            throws InventoryOperationException {

        Warehouse warehouse = new Warehouse(
                "Main Warehouse",
                500
        );

        warehouse.registerProduct(
                new Product(
                        "TS-001",
                        "Temperature Sensor"
                ),
                200,
                40
        );

        warehouse.registerProduct(
                new Product(
                        "EM-001",
                        "Electric Motor"
                ),
                100,
                20
        );

        return warehouse;
    }

    private static void printMenu() {

        System.out.println();
        System.out.println("1. Show warehouse status");
        System.out.println("2. Receive products");
        System.out.println("3. Reserve products");
        System.out.println("4. Cancel reservation");
        System.out.println("5. Ship products");
        System.out.println("6. Register new product");
        System.out.println("7. Find product");
        System.out.println("0. Exit");
    }

    private static void printWarehouseStatus(Warehouse warehouse)
            throws InventoryOperationException {

        System.out.println();
        System.out.println("=== Warehouse status ===");

        System.out.println(
                "Warehouse: " + warehouse.getName()
        );

        System.out.println(
                "Capacity: " + warehouse.getCapacity()
        );

        System.out.println(
                "Total stock: " + warehouse.getStock()
        );

        System.out.println(
                "Total reserved: " + warehouse.getReserved()
        );

        System.out.println(
                "Total available: " +
                        warehouse.getAvailableQuantity()
        );

        System.out.println(
                "Free capacity: " + warehouse.getFreeCapacity()
        );

        System.out.printf(
                "Utilization: %.2f%%%n",
                warehouse.getUtilization()
        );

        System.out.println();
        System.out.println("=== Products ===");

        for (Product product : warehouse.getProducts()) {

            String sku = product.getSku();

            System.out.println(
                    sku + " - " + product.getName()
            );

            System.out.println(
                    "Stock: " + warehouse.getStock(sku)
            );

            System.out.println(
                    "Reserved: " + warehouse.getReserved(sku)
            );

            System.out.println(
                    "Available: " +
                            warehouse.getAvailableQuantity(sku)
            );

            System.out.println("--------------------");
        }
    }

    private static void registerProduct(
            Scanner scanner,
            Warehouse warehouse
    ) throws InventoryOperationException {

        String sku = readText(
                scanner,
                "Enter new product SKU: "
        );

        String name = readText(
                scanner,
                "Enter product name: "
        );

        Product product = new Product(sku, name);

        warehouse.registerProduct(
                product,
                0,
                0
        );

        System.out.println(
                "Product registered successfully."
        );
    }

    private static void findProduct(
            Scanner scanner,
            Warehouse warehouse
    ) {

        String sku = readText(
                scanner,
                "Enter product SKU: "
        );

        warehouse.findProduct(sku).ifPresentOrElse(
                product -> System.out.println(
                        "Found: " +
                                product.getSku() +
                                " - " +
                                product.getName()
                ),
                () -> System.out.println(
                        "Product not found."
                )
        );
    }

    private static String readText(
            Scanner scanner,
            String prompt
    ) {

        while (true) {

            System.out.print(prompt);

            String value = scanner.nextLine().trim();

            if (!value.isBlank()) {
                return value;
            }

            System.out.println(
                    "Value cannot be empty. Try again."
            );
        }
    }

    private static int readInt(
            Scanner scanner,
            String prompt
    ) {

        while (true) {

            System.out.print(prompt);

            try {

                return Integer.parseInt(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException exception) {

                System.out.println(
                        "Invalid number. Try again."
                );
            }
        }
    }
}