package com.logisticsflow.dto;

import com.logisticsflow.model.OrderStatus;
import com.logisticsflow.model.SalesOrder;

import java.time.Instant;
import java.util.List;

public record SalesOrderDto(
        Long id,
        String orderNumber,
        String customerName,
        Long warehouseId,
        String warehouseCode,
        OrderStatus status,
        Instant createdAt,
        List<OrderItemDto> items,
        long totalQuantity
) {

    public static SalesOrderDto from(
            SalesOrder order
    ) {

        List<OrderItemDto> items =
                order.getItems()
                        .stream()
                        .map(OrderItemDto::from)
                        .toList();

        long totalQuantity = items.stream()
                .mapToLong(OrderItemDto::quantity)
                .sum();

        return new SalesOrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getWarehouse().getId(),
                order.getWarehouse().getCode(),
                order.getStatus(),
                order.getCreatedAt(),
                items,
                totalQuantity
        );
    }
}