package com.logisticsflow.dto;

import com.logisticsflow.model.OrderItem;

public record OrderItemDto(
        Long id,
        Long productId,
        String sku,
        String productName,
        int quantity
) {

    public static OrderItemDto from(
            OrderItem item
    ) {

        return new OrderItemDto(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getQuantity()
        );
    }
}