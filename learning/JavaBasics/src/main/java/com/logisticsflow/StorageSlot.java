package com.logisticsflow;

public class StorageSlot<T> {

    private final T item;

    public StorageSlot(T item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Item is required."
            );
        }

        this.item = item;
    }

    public T getItem() {
        return item;
    }
}