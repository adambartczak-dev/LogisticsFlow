package com.logisticsflow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Warehouse {

    private final String name;
    private final int capacity;

    private final Map<String, InventoryItem> inventory =
            new LinkedHashMap<>();

    public Warehouse(String name, int capacity) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Warehouse name is required."
            );
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Invalid warehouse capacity."
            );
        }

        this.name = name;
        this.capacity = capacity;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public synchronized void registerProduct(
            Product product,
            int stock,
            int reserved
    ) throws InventoryOperationException {

        if (product == null) {
            throw new InventoryOperationException(
                    "Product is required."
            );
        }

        if (inventory.containsKey(product.getSku())) {
            throw new InventoryOperationException(
                    "Product with this SKU already exists."
            );
        }

        if (stock < 0 || reserved < 0 || reserved > stock) {
            throw new InventoryOperationException(
                    "Invalid inventory state."
            );
        }

        if (stock > getFreeCapacity()) {
            throw new InventoryOperationException(
                    "Insufficient warehouse capacity."
            );
        }

        inventory.put(
                product.getSku(),
                new InventoryItem(product, stock, reserved)
        );
    }

    public synchronized List<Product> getProducts() {

        return inventory.values().stream()
                .map(InventoryItem::getProduct)
                .toList();
    }

    public synchronized Optional<Product> findProduct(
            String sku
    ) {

        return Optional.ofNullable(inventory.get(sku))
                .map(InventoryItem::getProduct);
    }

    public synchronized int getStock() {

        return inventory.values().stream()
                .mapToInt(InventoryItem::getStock)
                .sum();
    }

    public synchronized int getReserved() {

        return inventory.values().stream()
                .mapToInt(InventoryItem::getReserved)
                .sum();
    }

    public synchronized int getAvailableQuantity() {

        return getStock() - getReserved();
    }

    public synchronized int getStock(String sku)
            throws InventoryOperationException {

        return requireItem(sku).getStock();
    }

    public synchronized int getReserved(String sku)
            throws InventoryOperationException {

        return requireItem(sku).getReserved();
    }

    public synchronized int getAvailableQuantity(String sku)
            throws InventoryOperationException {

        return requireItem(sku).getAvailableQuantity();
    }

    public synchronized int getFreeCapacity() {

        return capacity - getStock();
    }

    public synchronized double getUtilization() {

        return (double) getStock() / capacity * 100;
    }

    public synchronized void receive(
            String sku,
            int quantity
    ) throws InventoryOperationException {

        InventoryItem item = requireItem(sku);

        if (quantity > getFreeCapacity()) {
            throw new InventoryOperationException(
                    "Insufficient warehouse capacity."
            );
        }

        item.receive(quantity);
    }

    public synchronized void reserve(
            String sku,
            int quantity
    ) throws InventoryOperationException {

        requireItem(sku).reserve(quantity);
    }

    public synchronized void cancelReservation(
            String sku,
            int quantity
    ) throws InventoryOperationException {

        requireItem(sku).cancelReservation(quantity);
    }

    public synchronized void ship(
            String sku,
            int quantity
    ) throws InventoryOperationException {

        requireItem(sku).ship(quantity);
    }

    private InventoryItem requireItem(String sku)
            throws InventoryOperationException {

        return Optional.ofNullable(inventory.get(sku))
                .orElseThrow(
                        () -> new InventoryOperationException(
                                "Product not found: " + sku
                        )
                );
    }
}