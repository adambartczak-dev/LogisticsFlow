package com.logisticsflow.service;

import com.logisticsflow.dto.InventoryItemDto;
import com.logisticsflow.dto.InventoryOperationRequest;
import com.logisticsflow.exception.BusinessConflictException;
import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.Product;
import com.logisticsflow.model.Warehouse;
import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.ProductRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryItemRepository
            inventoryItemRepository;

    private final WarehouseRepository warehouseRepository;

    private final ProductRepository productRepository;

    public InventoryService(
            InventoryItemRepository inventoryItemRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository
    ) {

        this.inventoryItemRepository =
                inventoryItemRepository;

        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<InventoryItemDto> getInventory(
            Long warehouseId
    ) {

        List<InventoryItem> items;

        if (warehouseId == null) {

            items = inventoryItemRepository
                    .findAllWithDetails();

        } else {

            if (warehouseId <= 0) {

                throw new IllegalArgumentException(
                        "Warehouse ID must be positive."
                );
            }

            items = inventoryItemRepository
                    .findByWarehouseIdWithDetails(
                            warehouseId
                    );
        }

        return items.stream()
                .map(InventoryItemDto::from)
                .toList();
    }

    @Transactional
    public InventoryItemDto receive(
            InventoryOperationRequest request
    ) {

        validateRequest(request);

        Warehouse warehouse =
                getLockedWarehouse(request.warehouseId());

        Product product =
                getRequiredProduct(request.productId());

        long totalStock = inventoryItemRepository
                .getTotalStockByWarehouseId(
                        warehouse.getId()
                );

        long freeCapacity =
                (long) warehouse.getCapacity() - totalStock;

        if (request.quantity() > freeCapacity) {

            throw new BusinessConflictException(
                    "Insufficient warehouse capacity."
            );
        }

        InventoryItem item = inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(
                        warehouse.getId(),
                        product.getId()
                )
                .orElseGet(
                        () -> new InventoryItem(
                                warehouse,
                                product,
                                0,
                                0
                        )
                );

        item.receive(request.quantity());

        if (item.getId() == null) {

            item = inventoryItemRepository.save(item);
        }

        return InventoryItemDto.from(item);
    }

    @Transactional
    public InventoryItemDto issue(
            InventoryOperationRequest request
    ) {

        validateRequest(request);

        Warehouse warehouse =
                getLockedWarehouse(request.warehouseId());

        Product product =
                getRequiredProduct(request.productId());

        InventoryItem item = inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(
                        warehouse.getId(),
                        product.getId()
                )
                .orElseThrow(
                        () -> new BusinessConflictException(
                                "Product is not stocked in this warehouse."
                        )
                );

        item.issue(request.quantity());

        return InventoryItemDto.from(item);
    }

    private void validateRequest(
            InventoryOperationRequest request
    ) {

        if (request.warehouseId() == null
                || request.warehouseId() <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse ID must be positive."
            );
        }

        if (request.productId() == null
                || request.productId() <= 0) {

            throw new IllegalArgumentException(
                    "Product ID must be positive."
            );
        }

        if (request.quantity() == null
                || request.quantity() <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }
    }

    private Warehouse getLockedWarehouse(Long id) {

        return warehouseRepository
                .findByIdForUpdate(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Warehouse not found with ID: " + id
                        )
                );
    }

    private Product getRequiredProduct(Long id) {

        return productRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with ID: " + id
                        )
                );
    }
}