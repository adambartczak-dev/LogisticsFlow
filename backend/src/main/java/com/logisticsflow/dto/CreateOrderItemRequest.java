package com.logisticsflow.dto;

public record CreateOrderItemRequest(
        Long productId,
        Integer quantity
) {
}