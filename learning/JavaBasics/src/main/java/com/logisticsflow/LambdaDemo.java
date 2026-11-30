package com.logisticsflow;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class LambdaDemo {

    public static void main(String[] args) {

        List<Product> products = List.of(
                new Product("TS-001", "Temperature Sensor"),
                new Product("EM-001", "Electric Motor"),
                new Product("PLC-001", "PLC Controller")
        );

        System.out.println("=== Consumer ===");

        Consumer<Product> printProduct =
                product -> System.out.println(product.getName());

        products.forEach(printProduct);

        System.out.println();
        System.out.println("=== Predicate ===");

        Predicate<Product> isElectricMotor =
                product -> product.getSku().equals("EM-001");

        System.out.println(
                isElectricMotor.test(products.get(1))
        );

        System.out.println();
        System.out.println("=== Function ===");

        Function<Product, String> extractName =
                Product::getName;

        String productName = extractName.apply(products.get(0));

        System.out.println(productName);

        System.out.println();
        System.out.println("=== Supplier ===");

        Supplier<Product> createProduct =
                () -> new Product("HMI-001", "HMI Panel");

        Product newProduct = createProduct.get();

        System.out.println(newProduct.getName());
    }
}