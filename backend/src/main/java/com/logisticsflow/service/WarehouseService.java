package com.logisticsflow.service;

import com.logisticsflow.dto.CreateWarehouseRequest;
import com.logisticsflow.dto.UpdateWarehouseRequest;
import com.logisticsflow.dto.WarehouseDto;
import com.logisticsflow.dto.WarehouseSummaryDto;
import com.logisticsflow.exception.BusinessConflictException;
import com.logisticsflow.model.Warehouse;
import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    private final InventoryItemRepository
            inventoryItemRepository;

    public WarehouseService(
            WarehouseRepository warehouseRepository,
            InventoryItemRepository inventoryItemRepository
    ) {

        this.warehouseRepository = warehouseRepository;
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public List<Warehouse> getAllWarehouses() {

        return warehouseRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );
    }

    public Optional<Warehouse> getWarehouseById(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse ID must be positive."
            );
        }

        return warehouseRepository.findById(id);
    }

    public Optional<Warehouse> getWarehouseByCode(
            String code
    ) {

        if (code == null || code.isBlank()) {

            throw new IllegalArgumentException(
                    "Warehouse code is required."
            );
        }

        return warehouseRepository.findByCode(code.trim());
    }

    @Transactional(readOnly = true)
    public WarehouseSummaryDto getWarehouseSummary() {

        return warehouseRepository.getSummary();
    }

    public List<Warehouse> getWarehousesByMinimumCapacity(
            int minimumCapacity
    ) {

        if (minimumCapacity <= 0) {

            throw new IllegalArgumentException(
                    "Minimum capacity must be positive."
            );
        }

        return warehouseRepository
                .findByCapacityGreaterThanEqualOrderByIdAsc(
                        minimumCapacity
                );
    }

    @Transactional
    public WarehouseDto createWarehouse(
            CreateWarehouseRequest request
    ) {

        if (request.capacity() == null) {

            throw new IllegalArgumentException(
                    "Warehouse capacity is required."
            );
        }

        Warehouse warehouse = new Warehouse(
                request.code(),
                request.name(),
                request.capacity()
        );

        if (warehouseRepository
                .findByCode(warehouse.getCode())
                .isPresent()) {

            throw new BusinessConflictException(
                    "Warehouse code already exists."
            );
        }

        Warehouse savedWarehouse =
                warehouseRepository.save(warehouse);

        return WarehouseDto.from(savedWarehouse);
    }

    @Transactional
    public WarehouseDto updateWarehouse(
            Long id,
            UpdateWarehouseRequest request
    ) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse ID must be positive."
            );
        }

        if (request.capacity() == null
                || request.capacity() <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse capacity must be positive."
            );
        }

        Warehouse warehouse = warehouseRepository
                .findByIdForUpdate(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Warehouse not found with ID: " + id
                        )
                );

        long totalStock = inventoryItemRepository
                .getTotalStockByWarehouseId(id);

        if (request.capacity() < totalStock) {

            throw new BusinessConflictException(
                    "Warehouse capacity cannot be lower than current stock."
            );
        }

        warehouse.updateDetails(
                request.name(),
                request.capacity()
        );

        return WarehouseDto.from(warehouse);
    }
}