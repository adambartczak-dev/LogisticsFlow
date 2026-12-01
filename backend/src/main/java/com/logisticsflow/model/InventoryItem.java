package com.logisticsflow.model;

import com.logisticsflow.exception.BusinessConflictException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "inventory_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_inventory_warehouse_product",
                columnNames = {
                        "warehouse_id",
                        "product_id"
                }
        )
)
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "warehouse_id",
            nullable = false
    )
    private Warehouse warehouse;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "product_id",
            nullable = false
    )
    private Product product;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private int reserved;

    protected InventoryItem() {
    }

    public InventoryItem(
            Warehouse warehouse,
            Product product,
            int stock,
            int reserved
    ) {

        if (warehouse == null) {

            throw new IllegalArgumentException(
                    "Warehouse is required."
            );
        }

        if (product == null) {

            throw new IllegalArgumentException(
                    "Product is required."
            );
        }

        if (stock < 0) {

            throw new IllegalArgumentException(
                    "Stock cannot be negative."
            );
        }

        if (reserved < 0 || reserved > stock) {

            throw new IllegalArgumentException(
                    "Invalid reserved quantity."
            );
        }

        this.warehouse = warehouse;
        this.product = product;
        this.stock = stock;
        this.reserved = reserved;
    }

    public void receive(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        if ((long) stock + quantity > Integer.MAX_VALUE) {

            throw new BusinessConflictException(
                    "Maximum stock quantity exceeded."
            );
        }

        stock += quantity;
    }

    public void issue(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        if (quantity > getAvailableQuantity()) {

            throw new BusinessConflictException(
                    "Insufficient available stock."
            );
        }

        stock -= quantity;
    }

    public void reserve(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        if (quantity > getAvailableQuantity()) {

            throw new BusinessConflictException(
                    "Insufficient available stock for reservation."
            );
        }

        reserved += quantity;
    }

    public void releaseReservation(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        if (quantity > reserved) {

            throw new BusinessConflictException(
                    "Cannot release more than reserved quantity."
            );
        }

        reserved -= quantity;
    }

    public void shipReserved(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        if (quantity > reserved) {

            throw new BusinessConflictException(
                    "Insufficient reserved stock for shipment."
            );
        }

        stock -= quantity;
        reserved -= quantity;
    }

    public Long getId() {
        return id;
    }

    public Warehouse getWarehouse() {
        return warehouse;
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
}