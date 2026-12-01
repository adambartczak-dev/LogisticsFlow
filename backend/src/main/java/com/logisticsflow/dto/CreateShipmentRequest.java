package com.logisticsflow.dto;

public record CreateShipmentRequest(
        Long orderId,
        String deliveryAddress
) {
}