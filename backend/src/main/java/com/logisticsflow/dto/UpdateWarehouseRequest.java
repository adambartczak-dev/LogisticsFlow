package com.logisticsflow.dto;

public record UpdateWarehouseRequest(
        String name,
        Integer capacity
) {
}