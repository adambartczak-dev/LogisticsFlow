package com.logisticsflow.service;

import com.logisticsflow.dto.CreateOrderItemRequest;
import com.logisticsflow.dto.CreateOrderRequest;
import com.logisticsflow.dto.SalesOrderDto;
import com.logisticsflow.exception.BusinessConflictException;
import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.OrderItem;
import com.logisticsflow.model.Product;
import com.logisticsflow.model.SalesOrder;
import com.logisticsflow.model.Warehouse;
import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.ProductRepository;
import com.logisticsflow.repository.SalesOrderRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SalesOrderService {

    private final SalesOrderRepository salesOrderRepository;

    private final WarehouseRepository warehouseRepository;

    private final ProductRepository productRepository;

    private final InventoryItemRepository inventoryItemRepository;

    private final Clock clock;

    public SalesOrderService(
            SalesOrderRepository salesOrderRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository,
            InventoryItemRepository inventoryItemRepository,
            Clock clock
    ) {

        this.salesOrderRepository = salesOrderRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<SalesOrderDto> getAllOrders() {

        return salesOrderRepository
                .findAllByOrderByIdDesc()
                .stream()
                .map(SalesOrderDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalesOrderDto getOrderById(Long id) {

        validateOrderId(id);

        SalesOrder order = getRequiredOrder(id);

        return SalesOrderDto.from(order);
    }

    @Transactional
    public SalesOrderDto createOrder(
            CreateOrderRequest request
    ) {

        validateCreateRequest(request);

        Warehouse warehouse = getLockedWarehouse(
                request.warehouseId()
        );

        SalesOrder order = new SalesOrder(
                request.orderNumber(),
                request.customerName(),
                warehouse,
                Instant.now(clock)
        );

        if (salesOrderRepository.existsByOrderNumber(
                order.getOrderNumber()
        )) {

            throw new BusinessConflictException(
                    "Order number already exists."
            );
        }

        for (CreateOrderItemRequest itemRequest
                : request.items()) {

            Product product = getRequiredProduct(
                    itemRequest.productId()
            );

            InventoryItem inventoryItem =
                    getRequiredInventoryItem(
                            warehouse.getId(),
                            product.getId()
                    );

            if (itemRequest.quantity()
                    > inventoryItem.getAvailableQuantity()) {

                throw new BusinessConflictException(
                        "Insufficient available stock for product: "
                                + product.getSku()
                );
            }

            inventoryItem.reserve(
                    itemRequest.quantity()
            );

            order.addItem(
                    product,
                    itemRequest.quantity()
            );
        }

        SalesOrder savedOrder =
                salesOrderRepository.save(order);

        return SalesOrderDto.from(savedOrder);
    }

    @Transactional
    public SalesOrderDto cancelOrder(Long id) {

        validateOrderId(id);

        Long warehouseId = salesOrderRepository
                .findWarehouseIdByOrderId(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found with ID: " + id
                        )
                );

        Warehouse warehouse =
                getLockedWarehouse(warehouseId);

        SalesOrder order =
                getRequiredOrder(id);

        order.cancel();

        for (OrderItem item : order.getItems()) {

            InventoryItem inventoryItem =
                    getRequiredInventoryItem(
                            warehouse.getId(),
                            item.getProduct().getId()
                    );

            inventoryItem.releaseReservation(
                    item.getQuantity()
            );
        }

        return SalesOrderDto.from(order);
    }

    private void validateCreateRequest(
            CreateOrderRequest request
    ) {

        if (request.warehouseId() == null
                || request.warehouseId() <= 0) {

            throw new IllegalArgumentException(
                    "Warehouse ID must be positive."
            );
        }

        if (request.items() == null
                || request.items().isEmpty()) {

            throw new IllegalArgumentException(
                    "Order must contain at least one item."
            );
        }

        Set<Long> productIds = new HashSet<>();

        for (CreateOrderItemRequest item
                : request.items()) {

            if (item == null) {

                throw new IllegalArgumentException(
                        "Order item is required."
                );
            }

            if (item.productId() == null
                    || item.productId() <= 0) {

                throw new IllegalArgumentException(
                        "Product ID must be positive."
                );
            }

            if (item.quantity() == null
                    || item.quantity() <= 0) {

                throw new IllegalArgumentException(
                        "Quantity must be positive."
                );
            }

            if (!productIds.add(item.productId())) {

                throw new IllegalArgumentException(
                        "Duplicate product in order."
                );
            }
        }
    }

    private void validateOrderId(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Order ID must be positive."
            );
        }
    }

    private SalesOrder getRequiredOrder(Long id) {

        return salesOrderRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found with ID: " + id
                        )
                );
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

    private InventoryItem getRequiredInventoryItem(
            Long warehouseId,
            Long productId
    ) {

        return inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(
                        warehouseId,
                        productId
                )
                .orElseThrow(
                        () -> new BusinessConflictException(
                                "Product " + productId
                                        + " is not stocked in warehouse "
                                        + warehouseId + "."
                        )
                );
    }
}