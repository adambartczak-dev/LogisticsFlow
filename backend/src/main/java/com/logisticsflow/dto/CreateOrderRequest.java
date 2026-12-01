package com.logisticsflow.dto;

import java.util.List;

public record CreateOrderRequest(
        String orderNumber,
        String customerName,
        Long warehouseId,
        List<CreateOrderItemRequest> items
) {
}