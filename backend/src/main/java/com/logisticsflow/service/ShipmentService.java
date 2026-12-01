package com.logisticsflow.service;

import com.logisticsflow.dto.CreateShipmentRequest;
import com.logisticsflow.dto.ShipmentDto;
import com.logisticsflow.exception.BusinessConflictException;
import com.logisticsflow.integration.CarrierClient;
import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.OrderItem;
import com.logisticsflow.model.SalesOrder;
import com.logisticsflow.model.Shipment;
import com.logisticsflow.model.ShipmentStatus;
import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.SalesOrderRepository;
import com.logisticsflow.repository.ShipmentRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    private final SalesOrderRepository salesOrderRepository;

    private final WarehouseRepository warehouseRepository;

    private final InventoryItemRepository inventoryItemRepository;

    private final CarrierClient carrierClient;

    private final Clock clock;

    public ShipmentService(
            ShipmentRepository shipmentRepository,
            SalesOrderRepository salesOrderRepository,
            WarehouseRepository warehouseRepository,
            InventoryItemRepository inventoryItemRepository,
            CarrierClient carrierClient,
            Clock clock
    ) {

        this.shipmentRepository = shipmentRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.carrierClient = carrierClient;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ShipmentDto> getAllShipments() {

        return shipmentRepository
                .findAllByOrderByIdDesc()
                .stream()
                .map(ShipmentDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShipmentDto getShipmentById(Long id) {

        validateShipmentId(id);

        Shipment shipment = shipmentRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Shipment not found with ID: " + id
                        )
                );

        return ShipmentDto.from(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentDto getByTrackingNumber(
            String trackingNumber
    ) {

        if (trackingNumber == null
                || trackingNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "Tracking number is required."
            );
        }

        Shipment shipment = shipmentRepository
                .findByTrackingNumber(
                        trackingNumber.trim()
                )
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Shipment not found."
                        )
                );

        return ShipmentDto.from(shipment);
    }

    @Transactional
    public ShipmentDto createShipment(
            CreateShipmentRequest request
    ) {

        validateCreateRequest(request);

        Long orderId = request.orderId();

        Long warehouseId = salesOrderRepository
                .findWarehouseIdByOrderId(orderId)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found with ID: " + orderId
                        )
                );

        warehouseRepository
                .findByIdForUpdate(warehouseId)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Warehouse not found with ID: "
                                        + warehouseId
                        )
                );

        SalesOrder order = salesOrderRepository
                .findById(orderId)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found with ID: " + orderId
                        )
                );

        order.markShipped();

        for (OrderItem item : order.getItems()) {

            InventoryItem inventoryItem =
                    inventoryItemRepository
                            .findByWarehouse_IdAndProduct_Id(
                                    warehouseId,
                                    item.getProduct().getId()
                            )
                            .orElseThrow(
                                    () -> new BusinessConflictException(
                                            "Inventory item not found for product: "
                                                    + item.getProduct().getSku()
                                    )
                            );

            inventoryItem.shipReserved(
                    item.getQuantity()
            );
        }

        String trackingNumber =
                carrierClient.createTrackingNumber();

        Shipment shipment = new Shipment(
                order,
                trackingNumber,
                carrierClient.getCarrierName(),
                request.deliveryAddress(),
                Instant.now(clock)
        );

        Shipment savedShipment =
                shipmentRepository.save(shipment);

        return ShipmentDto.from(savedShipment);
    }

    @Transactional
    public ShipmentDto refreshStatus(Long id) {

        validateShipmentId(id);

        Shipment shipment = shipmentRepository
                .findByIdForUpdate(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Shipment not found with ID: " + id
                        )
                );

        if (shipment.getStatus()
                == ShipmentStatus.DELIVERED) {

            throw new BusinessConflictException(
                    "Shipment has already been delivered."
            );
        }

        ShipmentStatus nextStatus =
                carrierClient.getNextStatus(
                        shipment.getTrackingNumber(),
                        shipment.getStatus()
                );

        shipment.updateStatus(
                nextStatus,
                Instant.now(clock)
        );

        return ShipmentDto.from(shipment);
    }

    private void validateShipmentId(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Shipment ID must be positive."
            );
        }
    }

    private void validateCreateRequest(
            CreateShipmentRequest request
    ) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Shipment request is required."
            );
        }

        if (request.orderId() == null
                || request.orderId() <= 0) {

            throw new IllegalArgumentException(
                    "Order ID must be positive."
            );
        }

        if (request.deliveryAddress() == null
                || request.deliveryAddress().isBlank()) {

            throw new IllegalArgumentException(
                    "Delivery address is required."
            );
        }

        if (request.deliveryAddress().trim().length() > 250) {

            throw new IllegalArgumentException(
                    "Delivery address cannot exceed 250 characters."
            );
        }
    }
}