package com.logisticsflow.dto;

import com.logisticsflow.model.InventoryItem;

public record InventoryItemDto(
        Long id,
        Long warehouseId,
        String warehouseCode,
        Long productId,
        String sku,
        String productName,
        int stock,
        int reserved,
        int availableQuantity
) {

    public static InventoryItemDto from(
            InventoryItem item
    ) {

        return new InventoryItemDto(
                item.getId(),
                item.getWarehouse().getId(),
                item.getWarehouse().getCode(),
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getStock(),
                item.getReserved(),
                item.getAvailableQuantity()
        );
    }
}