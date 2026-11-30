package com.logisticsflow;

public class InventoryItem {

    private final Product product;
    private int stock;
    private int reserved;

    public InventoryItem(Product product, int stock, int reserved) {

        if (product == null) {
            throw new IllegalArgumentException("Product is required.");
        }

        if (stock < 0 || reserved < 0 || reserved > stock) {
            throw new IllegalArgumentException(
                    "Invalid inventory state."
            );
        }

        this.product = product;
        this.stock = stock;
        this.reserved = reserved;
    }

    public Product getProduct() {
        return product;
    }

    public int getStock() {
        return stock;
    }

    public int getReserved() {
        return reserved;
    }

    public int getAvailableQuantity() {
        return stock - reserved;
    }

    void receive(int quantity)
            throws InventoryOperationException {

        validatePositiveQuantity(quantity);

        if (quantity > Integer.MAX_VALUE - stock) {
            throw new InventoryOperationException(
                    "Maximum stock value exceeded."
            );
        }

        stock += quantity;
    }

    public void reserve(int quantity)
            throws InventoryOperationException {

        validatePositiveQuantity(quantity);

        if (quantity > getAvailableQuantity()) {
            throw new InventoryOperationException(
                    "Not enough available products."
            );
        }

        reserved += quantity;
    }

    public void cancelReservation(int quantity)
            throws InventoryOperationException {

        validatePositiveQuantity(quantity);

        if (quantity > reserved) {
            throw new InventoryOperationException(
                    "Cannot cancel more products than reserved."
            );
        }

        reserved -= quantity;
    }

    public void ship(int quantity)
            throws InventoryOperationException {

        validatePositiveQuantity(quantity);

        if (quantity > reserved) {
            throw new InventoryOperationException(
                    "Cannot ship more products than reserved."
            );
        }

        stock -= quantity;
        reserved -= quantity;
    }

    private static void validatePositiveQuantity(int quantity)
            throws InventoryOperationException {

        if (quantity <= 0) {
            throw new InventoryOperationException(
                    "Quantity must be greater than zero."
            );
        }
    }
}