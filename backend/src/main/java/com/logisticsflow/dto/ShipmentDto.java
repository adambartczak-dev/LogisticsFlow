package com.logisticsflow.dto;

import com.logisticsflow.model.OrderStatus;
import com.logisticsflow.model.Shipment;
import com.logisticsflow.model.ShipmentStatus;

import java.time.Instant;

public record ShipmentDto(
        Long id,
        Long orderId,
        String orderNumber,
        String customerName,
        Long warehouseId,
        String warehouseCode,
        OrderStatus orderStatus,
        String trackingNumber,
        String carrier,
        String deliveryAddress,
        ShipmentStatus status,
        Instant dispatchedAt,
        Instant updatedAt
) {

    public static ShipmentDto from(
            Shipment shipment
    ) {

        return new ShipmentDto(
                shipment.getId(),
                shipment.getSalesOrder().getId(),
                shipment.getSalesOrder().getOrderNumber(),
                shipment.getSalesOrder().getCustomerName(),
                shipment.getSalesOrder().getWarehouse().getId(),
                shipment.getSalesOrder().getWarehouse().getCode(),
                shipment.getSalesOrder().getStatus(),
                shipment.getTrackingNumber(),
                shipment.getCarrier(),
                shipment.getDeliveryAddress(),
                shipment.getStatus(),
                shipment.getDispatchedAt(),
                shipment.getUpdatedAt()
        );
    }
}