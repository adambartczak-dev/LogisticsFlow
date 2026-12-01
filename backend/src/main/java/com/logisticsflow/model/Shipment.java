package com.logisticsflow.model;

import com.logisticsflow.exception.BusinessConflictException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "order_id",
            nullable = false,
            unique = true
    )
    private SalesOrder salesOrder;

    @Column(
            name = "tracking_number",
            nullable = false,
            unique = true,
            length = 50
    )
    private String trackingNumber;

    @Column(nullable = false, length = 100)
    private String carrier;

    @Column(
            name = "delivery_address",
            nullable = false,
            length = 250
    )
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status;

    @Column(
            name = "dispatched_at",
            nullable = false
    )
    private Instant dispatchedAt;

    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;

    protected Shipment() {
    }

    public Shipment(
            SalesOrder salesOrder,
            String trackingNumber,
            String carrier,
            String deliveryAddress,
            Instant dispatchedAt
    ) {

        if (salesOrder == null) {

            throw new IllegalArgumentException(
                    "Order is required."
            );
        }

        if (salesOrder.getStatus() != OrderStatus.SHIPPED) {

            throw new BusinessConflictException(
                    "Order must be marked as shipped."
            );
        }

        this.trackingNumber = validateText(
                trackingNumber,
                "Tracking number",
                50
        );

        this.carrier = validateText(
                carrier,
                "Carrier",
                100
        );

        this.deliveryAddress = validateText(
                deliveryAddress,
                "Delivery address",
                250
        );

        if (dispatchedAt == null) {

            throw new IllegalArgumentException(
                    "Dispatch time is required."
            );
        }

        this.salesOrder = salesOrder;
        this.status = ShipmentStatus.DISPATCHED;
        this.dispatchedAt = dispatchedAt;
        this.updatedAt = dispatchedAt;
    }

    public void updateStatus(
            ShipmentStatus nextStatus,
            Instant updatedAt
    ) {

        boolean validTransition = switch (status) {

            case DISPATCHED ->
                    nextStatus == ShipmentStatus.IN_TRANSIT;

            case IN_TRANSIT ->
                    nextStatus == ShipmentStatus.DELIVERED;

            case DELIVERED -> false;
        };

        if (!validTransition) {

            throw new BusinessConflictException(
                    "Invalid shipment status transition."
            );
        }

        if (updatedAt == null
                || updatedAt.isBefore(this.updatedAt)) {

            throw new IllegalArgumentException(
                    "Invalid shipment update time."
            );
        }

        this.status = nextStatus;
        this.updatedAt = updatedAt;
    }

    private static String validateText(
            String value,
            String fieldName,
            int maxLength
    ) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }

        String normalized = value.trim();

        if (normalized.length() > maxLength) {

            throw new IllegalArgumentException(
                    fieldName + " cannot exceed "
                            + maxLength + " characters."
            );
        }

        return normalized;
    }

    public Long getId() {
        return id;
    }

    public SalesOrder getSalesOrder() {
        return salesOrder;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getCarrier() {
        return carrier;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}