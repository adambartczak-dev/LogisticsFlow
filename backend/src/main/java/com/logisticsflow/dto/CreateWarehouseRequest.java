package com.logisticsflow.dto;

public record CreateWarehouseRequest(
        String code,
        String name,
        Integer capacity
) {
}