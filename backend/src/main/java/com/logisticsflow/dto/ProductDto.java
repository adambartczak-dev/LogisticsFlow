package com.logisticsflow.dto;

import com.logisticsflow.model.Product;

public record ProductDto(
        Long id,
        String sku,
        String name
) {

    public static ProductDto from(Product product) {

        return new ProductDto(
                product.getId(),
                product.getSku(),
                product.getName()
        );
    }
}