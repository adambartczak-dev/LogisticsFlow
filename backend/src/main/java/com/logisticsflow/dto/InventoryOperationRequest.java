package com.logisticsflow.dto;

public record InventoryOperationRequest(
        Long warehouseId,
        Long productId,
        Integer quantity
) {
}