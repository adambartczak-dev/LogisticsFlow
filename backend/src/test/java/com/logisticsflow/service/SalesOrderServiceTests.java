package com.logisticsflow.service;

import com.logisticsflow.dto.CreateOrderItemRequest;
import com.logisticsflow.dto.CreateOrderRequest;
import com.logisticsflow.dto.SalesOrderDto;

import com.logisticsflow.exception.BusinessConflictException;

import com.logisticsflow.model.InventoryItem;
import com.logisticsflow.model.OrderStatus;
import com.logisticsflow.model.Product;
import com.logisticsflow.model.SalesOrder;
import com.logisticsflow.model.Warehouse;

import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.ProductRepository;
import com.logisticsflow.repository.SalesOrderRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Sales order service unit tests")
class SalesOrderServiceTests {

    private static final Instant FIXED_TIME =
            Instant.parse("2026-01-15T10:00:00Z");

    @Mock
    private SalesOrderRepository salesOrderRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    private SalesOrderService salesOrderService;

    private Warehouse warehouse;

    private Product product;

    private InventoryItem inventory;

    @BeforeEach
    void setUp() {

        Clock clock = Clock.fixed(
                FIXED_TIME,
                ZoneOffset.UTC
        );

        salesOrderService = new SalesOrderService(

                salesOrderRepository,

                warehouseRepository,

                productRepository,

                inventoryItemRepository,

                clock

        );

        warehouse = TestEntities.warehouse();

        product = TestEntities.product();

        inventory = TestEntities.inventory(
                warehouse,
                product
        );
    }

    private CreateOrderRequest createRequest(int quantity) {

        return new CreateOrderRequest(

                " SO-TEST-001 ",

                " Test Customer ",

                1L,

                List.of(
                        new CreateOrderItemRequest(
                                2L,
                                quantity
                        )
                )

        );
    }

    private void stubWarehouseAndOrderNumber() {

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(salesOrderRepository
                .existsByOrderNumber("SO-TEST-001"))
                .thenReturn(false);
    }

    private void stubProductAndInventory() {

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product));

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.of(inventory));
    }

    private SalesOrder existingOrder() {

        SalesOrder order = new SalesOrder(

                "SO-TEST-001",

                "Test Customer",

                warehouse,

                FIXED_TIME

        );

        order.addItem(product, 10);

        TestEntities.withId(
                order.getItems().getFirst(),
                100L
        );

        return TestEntities.withId(
                order,
                50L
        );
    }

    private void stubExistingOrder(SalesOrder order) {

        when(salesOrderRepository
                .findWarehouseIdByOrderId(50L))
                .thenReturn(Optional.of(1L));

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(salesOrderRepository.findById(50L))
                .thenReturn(Optional.of(order));
    }

    @Test
    void shouldCreateOrderAndReserveMultipleProducts() {

        stubWarehouseAndOrderNumber();

        stubProductAndInventory();

        Product secondProduct =
                TestEntities.withId(

                        new Product(
                                "EM-001",
                                "Electric Motor"
                        ),

                        3L

                );

        InventoryItem secondInventory =
                TestEntities.withId(

                        new InventoryItem(
                                warehouse,
                                secondProduct,
                                100,
                                20
                        ),

                        11L

                );

        when(productRepository.findById(3L))
                .thenReturn(Optional.of(secondProduct));

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 3L))
                .thenReturn(Optional.of(secondInventory));

        when(salesOrderRepository
                .save(any(SalesOrder.class)))
                .thenAnswer(invocation -> {

                    SalesOrder order =
                            invocation.getArgument(0);

                    long itemId = 100L;

                    for (var item : order.getItems()) {

                        TestEntities.withId(
                                item,
                                itemId++
                        );
                    }

                    return TestEntities.withId(
                            order,
                            50L
                    );
                });

        CreateOrderRequest request =
                new CreateOrderRequest(

                        " SO-TEST-001 ",

                        " Test Customer ",

                        1L,

                        List.of(

                                new CreateOrderItemRequest(
                                        2L,
                                        10
                                ),

                                new CreateOrderItemRequest(
                                        3L,
                                        5
                                )

                        )

                );

        SalesOrderDto result =
                salesOrderService.createOrder(request);

        assertAll(

                () -> assertEquals(50L, result.id()),

                () -> assertEquals(
                        "SO-TEST-001",
                        result.orderNumber()
                ),

                () -> assertEquals(
                        "Test Customer",
                        result.customerName()
                ),

                () -> assertEquals(
                        OrderStatus.RESERVED,
                        result.status()
                ),

                () -> assertEquals(
                        FIXED_TIME,
                        result.createdAt()
                ),

                () -> assertEquals(
                        2,
                        result.items().size()
                ),

                () -> assertEquals(
                        15L,
                        result.totalQuantity()
                ),

                () -> assertEquals(
                        2L,
                        result.items().get(0).productId()
                ),

                () -> assertEquals(
                        3L,
                        result.items().get(1).productId()
                )

        );

        assertAll(

                () -> assertEquals(
                        200,
                        inventory.getStock()
                ),

                () -> assertEquals(
                        50,
                        inventory.getReserved()
                ),

                () -> assertEquals(
                        150,
                        inventory.getAvailableQuantity()
                ),

                () -> assertEquals(
                        100,
                        secondInventory.getStock()
                ),

                () -> assertEquals(
                        25,
                        secondInventory.getReserved()
                ),

                () -> assertEquals(
                        75,
                        secondInventory.getAvailableQuantity()
                )

        );

        verify(salesOrderRepository)
                .save(any(SalesOrder.class));
    }

    @Test
    void shouldRejectDuplicateOrderNumber() {

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(salesOrderRepository
                .existsByOrderNumber("SO-TEST-001"))
                .thenReturn(true);

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> salesOrderService.createOrder(
                                createRequest(10)
                        )

                );

        assertEquals(

                "Order number already exists.",

                exception.getMessage()

        );

        verify(salesOrderRepository, never())
                .save(any(SalesOrder.class));

        verifyNoInteractions(
                productRepository,
                inventoryItemRepository
        );
    }

    @Test
    void shouldRejectDuplicateProductsBeforeRepositoryAccess() {

        CreateOrderRequest request =
                new CreateOrderRequest(

                        "SO-TEST-001",

                        "Test Customer",

                        1L,

                        List.of(

                                new CreateOrderItemRequest(
                                        2L,
                                        10
                                ),

                                new CreateOrderItemRequest(
                                        2L,
                                        5
                                )

                        )

                );

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> salesOrderService
                                .createOrder(request)

                );

        assertEquals(
                "Duplicate product in order.",
                exception.getMessage()
        );

        verifyNoInteractions(

                salesOrderRepository,

                warehouseRepository,

                productRepository,

                inventoryItemRepository

        );
    }

    @Test
    void shouldRejectOrderWithoutItems() {

        CreateOrderRequest request =
                new CreateOrderRequest(

                        "SO-TEST-001",

                        "Test Customer",

                        1L,

                        List.of()

                );

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> salesOrderService
                                .createOrder(request)

                );

        assertEquals(

                "Order must contain at least one item.",

                exception.getMessage()

        );

        verifyNoInteractions(

                salesOrderRepository,

                warehouseRepository,

                productRepository,

                inventoryItemRepository

        );
    }

    @Test
    void shouldRejectOrderWhenStockIsInsufficient() {

        stubWarehouseAndOrderNumber();

        stubProductAndInventory();

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> salesOrderService.createOrder(
                                createRequest(161)
                        )

                );

        assertEquals(

                "Insufficient available stock for product: TS-001",

                exception.getMessage()

        );

        assertAll(

                () -> assertEquals(
                        200,
                        inventory.getStock()
                ),

                () -> assertEquals(
                        40,
                        inventory.getReserved()
                ),

                () -> assertEquals(
                        160,
                        inventory.getAvailableQuantity()
                )

        );

        verify(salesOrderRepository, never())
                .save(any(SalesOrder.class));
    }

    @Test
    void shouldNotSaveOrderWhenSecondProductHasInsufficientStock() {

        stubWarehouseAndOrderNumber();

        stubProductAndInventory();

        Product secondProduct =
                TestEntities.withId(

                        new Product(
                                "EM-001",
                                "Electric Motor"
                        ),

                        3L

                );

        InventoryItem secondInventory =
                new InventoryItem(
                        warehouse,
                        secondProduct,
                        100,
                        20
                );

        when(productRepository.findById(3L))
                .thenReturn(Optional.of(secondProduct));

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 3L))
                .thenReturn(Optional.of(secondInventory));

        CreateOrderRequest request =
                new CreateOrderRequest(

                        "SO-TEST-001",

                        "Test Customer",

                        1L,

                        List.of(

                                new CreateOrderItemRequest(
                                        2L,
                                        10
                                ),

                                new CreateOrderItemRequest(
                                        3L,
                                        81
                                )

                        )

                );

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> salesOrderService
                                .createOrder(request)

                );

        assertEquals(

                "Insufficient available stock for product: EM-001",

                exception.getMessage()

        );

        verify(salesOrderRepository, never())
                .save(any(SalesOrder.class));

        assertEquals(
                20,
                secondInventory.getReserved()
        );
    }

    @Test
    void shouldCancelOrderAndReleaseReservation() {

        SalesOrder order = existingOrder();

        stubExistingOrder(order);

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.of(inventory));

        SalesOrderDto result =
                salesOrderService.cancelOrder(50L);

        assertAll(

                () -> assertEquals(
                        OrderStatus.CANCELLED,
                        result.status()
                ),

                () -> assertEquals(
                        OrderStatus.CANCELLED,
                        order.getStatus()
                ),

                () -> assertEquals(
                        200,
                        inventory.getStock()
                ),

                () -> assertEquals(
                        30,
                        inventory.getReserved()
                ),

                () -> assertEquals(
                        170,
                        inventory.getAvailableQuantity()
                )

        );

        verify(salesOrderRepository, never())
                .save(any(SalesOrder.class));
    }

    @Test
    void shouldRejectCancellationOfMissingOrder() {

        when(salesOrderRepository
                .findWarehouseIdByOrderId(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(

                        ResponseStatusException.class,

                        () -> salesOrderService
                                .cancelOrder(99L)

                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(

                warehouseRepository,

                productRepository,

                inventoryItemRepository

        );
    }

    @Test
    void shouldRejectCancellationOfCancelledOrder() {

        SalesOrder order = existingOrder();

        order.cancel();

        stubExistingOrder(order);

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> salesOrderService
                                .cancelOrder(50L)

                );

        assertEquals(

                "Only reserved orders can be cancelled.",

                exception.getMessage()

        );

        verifyNoInteractions(inventoryItemRepository);

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );
    }
}