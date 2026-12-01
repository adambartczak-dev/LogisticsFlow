package com.logisticsflow.dto;

public record CreateProductRequest(
        String sku,
        String name
) {
}