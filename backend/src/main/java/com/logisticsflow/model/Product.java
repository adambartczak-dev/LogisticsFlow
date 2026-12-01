package com.logisticsflow.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            unique = true,
            length = 50
    )
    private String sku;

    @Column(
            nullable = false,
            length = 150
    )
    private String name;

    protected Product() {
    }

    public Product(String sku, String name) {

        if (sku == null || sku.isBlank()) {

            throw new IllegalArgumentException(
                    "Product SKU is required."
            );
        }

        if (sku.trim().length() > 50) {

            throw new IllegalArgumentException(
                    "Product SKU cannot exceed 50 characters."
            );
        }

        this.sku = sku.trim();

        updateName(name);
    }

    public void updateName(String name) {

        if (name == null || name.isBlank()) {

            throw new IllegalArgumentException(
                    "Product name is required."
            );
        }

        if (name.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Product name cannot exceed 150 characters."
            );
        }

        this.name = name.trim();
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }
}