package com.logisticsflow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CollectionsDemo {

    public static void main(String[] args) {

        System.out.println("=== List ===");

        List<Product> products = new ArrayList<>();

        products.add(
                new Product("TS-001", "Temperature Sensor")
        );

        products.add(
                new Product("EM-001", "Electric Motor")
        );

        products.add(
                new Product("PLC-001", "PLC Controller")
        );

        System.out.println("Product count: " + products.size());

        for (Product product : products) {

            System.out.println(
                    product.getSku() + " - " + product.getName()
            );
        }

        System.out.println(
                "First product: " + products.get(0).getName()
        );

        System.out.println();
        System.out.println("=== Set ===");

        Set<String> productCodes = new HashSet<>();

        productCodes.add("TS-001");
        productCodes.add("EM-001");

        boolean duplicateAdded = productCodes.add("TS-001");

        System.out.println(
                "Duplicate added: " + duplicateAdded
        );

        System.out.println(
                "Unique codes: " + productCodes.size()
        );

        System.out.println(
                "Contains TS-001: " +
                        productCodes.contains("TS-001")
        );

        System.out.println();
        System.out.println("=== Map ===");

        Map<String, Product> productsBySku = new HashMap<>();

        for (Product product : products) {

            productsBySku.put(
                    product.getSku(),
                    product
            );
        }

        Product foundProduct = productsBySku.get("EM-001");

        System.out.println(
                "Found product: " + foundProduct.getName()
        );

        System.out.println(
                "Contains PLC-001: " +
                        productsBySku.containsKey("PLC-001")
        );

        productsBySku.remove("PLC-001");

        System.out.println(
                "Map size after removal: " +
                        productsBySku.size()
        );
    }
}