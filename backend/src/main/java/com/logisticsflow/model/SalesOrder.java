package com.logisticsflow.model;

import com.logisticsflow.exception.BusinessConflictException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_orders")
public class SalesOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "order_number",
            nullable = false,
            unique = true,
            length = 50
    )
    private String orderNumber;

    @Column(
            name = "customer_name",
            nullable = false,
            length = 150
    )
    private String customerName;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "warehouse_id",
            nullable = false
    )
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(
            mappedBy = "salesOrder",
            cascade = CascadeType.PERSIST,
            fetch = FetchType.LAZY
    )
    @OrderBy("id ASC")
    private List<OrderItem> items =
            new ArrayList<>();

    protected SalesOrder() {
    }

    public SalesOrder(
            String orderNumber,
            String customerName,
            Warehouse warehouse,
            Instant createdAt
    ) {

        if (orderNumber == null
                || orderNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Order number is required."
            );
        }

        if (orderNumber.trim().length() > 50) {

            throw new IllegalArgumentException(
                    "Order number cannot exceed 50 characters."
            );
        }

        if (customerName == null
                || customerName.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        if (customerName.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Customer name cannot exceed 150 characters."
            );
        }

        if (warehouse == null) {

            throw new IllegalArgumentException(
                    "Warehouse is required."
            );
        }

        if (createdAt == null) {

            throw new IllegalArgumentException(
                    "Creation time is required."
            );
        }

        this.orderNumber = orderNumber.trim();
        this.customerName = customerName.trim();
        this.warehouse = warehouse;
        this.createdAt = createdAt;
        this.status = OrderStatus.RESERVED;
    }

    public void addItem(
            Product product,
            int quantity
    ) {

        if (id != null
                || status != OrderStatus.RESERVED) {

            throw new BusinessConflictException(
                    "Items cannot be added to an existing order."
            );
        }

        if (product == null
                || product.getId() == null) {

            throw new IllegalArgumentException(
                    "Existing product is required."
            );
        }

        boolean alreadyExists = items.stream()
                .anyMatch(item ->
                        item.getProduct().getId()
                                .equals(product.getId())
                );

        if (alreadyExists) {

            throw new IllegalArgumentException(
                    "Duplicate product in order."
            );
        }

        OrderItem item = new OrderItem(
                this,
                product,
                quantity
        );

        items.add(item);
    }

    public void cancel() {

        if (status != OrderStatus.RESERVED) {

            throw new BusinessConflictException(
                    "Only reserved orders can be cancelled."
            );
        }

        status = OrderStatus.CANCELLED;
    }

    public void markShipped() {

        if (status != OrderStatus.RESERVED) {

            throw new BusinessConflictException(
                    "Only reserved orders can be shipped."
            );
        }

        if (items.isEmpty()) {

            throw new BusinessConflictException(
                    "An empty order cannot be shipped."
            );
        }

        status = OrderStatus.SHIPPED;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {

        return List.copyOf(items);
    }
}