package com.logisticsflow.dto;

import com.logisticsflow.model.Warehouse;

public record WarehouseDto(
        Long id,
        String code,
        String name,
        int capacity
) {

    public static WarehouseDto from(Warehouse warehouse) {

        return new WarehouseDto(
                warehouse.getId(),
                warehouse.getCode(),
                warehouse.getName(),
                warehouse.getCapacity()
        );
    }
}