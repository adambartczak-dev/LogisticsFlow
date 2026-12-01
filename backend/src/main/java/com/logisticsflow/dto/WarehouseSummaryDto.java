package com.logisticsflow.dto;

public record WarehouseSummaryDto(
        long warehouseCount,
        long totalCapacity
) {
}