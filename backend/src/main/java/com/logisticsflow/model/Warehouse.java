package com.logisticsflow.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            unique = true,
            length = 50
    )
    private String code;

    @Column(
            nullable = false,
            length = 150
    )
    private String name;

    @Column(nullable = false)
    private int capacity;

    @OneToMany(
            mappedBy = "warehouse",
            fetch = FetchType.LAZY
    )
    private List<InventoryItem> inventoryItems =
            new ArrayList<>();

    protected Warehouse() {
    }

    public Warehouse(
            String code,
            String name,
            int capacity
    ) {

        if (code == null || code.isBlank()) {

            throw new IllegalArgumentException(
                    "Warehouse code is required."
            );
        }

        if (code.trim().length() > 50) {

            throw new IllegalArgumentException(
                    "Warehouse code cannot exceed 50 characters."
            );
        }

        this.code = code.trim();

        updateDetails(name, capacity);
    }

    public void updateDetails(
            String name,
            int capacity
    ) {

        if (name == null || name.isBlank()) {

            throw new IllegalArgumentException(
                    "Warehouse name is required."
            );
        }

        if (name.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Warehouse name cannot exceed 150 characters."
            );
        }

        if (capacity <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse capacity must be positive."
            );
        }

        this.name = name.trim();
        this.capacity = capacity;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<InventoryItem> getInventoryItems() {

        return List.copyOf(inventoryItems);
    }
}