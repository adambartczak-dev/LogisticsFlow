package com.logisticsflow.service;

import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.Product;
import com.logisticsflow.model.Warehouse;

import org.springframework.test.util.ReflectionTestUtils;

final class TestEntities {

    private TestEntities() {
    }

    static <T> T withId(T entity, long id) {

        ReflectionTestUtils.setField(
                entity,
                "id",
                id
        );

        return entity;
    }

    static Warehouse warehouse() {

        return withId(

                new Warehouse(
                        "WH-001",
                        "Poznan Warehouse",
                        500
                ),

                1L
        );
    }

    static Product product() {

        return withId(

                new Product(
                        "TS-001",
                        "Temperature Sensor"
                ),

                2L
        );
    }

    static InventoryItem inventory(
            Warehouse warehouse,
            Product product
    ) {

        return withId(

                new InventoryItem(
                        warehouse,
                        product,
                        200,
                        40
                ),

                10L
        );
    }
}