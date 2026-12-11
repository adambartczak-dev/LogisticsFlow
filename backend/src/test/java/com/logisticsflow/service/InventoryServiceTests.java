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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Inventory service unit tests")
class InventoryServiceTests {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Warehouse warehouse;

    private Product product;

    private InventoryItem inventory;

    @BeforeEach
    void setUp() {

        warehouse = TestEntities.warehouse();

        product = TestEntities.product();

        inventory = TestEntities.inventory(
                warehouse,
                product
        );
    }

    private void stubWarehouseAndProduct() {

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product));
    }

    @Test
    void shouldReturnAllInventoryItems() {

        when(inventoryItemRepository.findAllWithDetails())
                .thenReturn(List.of(inventory));

        List<InventoryItemDto> result =
                inventoryService.getInventory(null);

        assertEquals(1, result.size());

        InventoryItemDto item = result.getFirst();

        assertAll(

                () -> assertEquals(10L, item.id()),

                () -> assertEquals(1L, item.warehouseId()),

                () -> assertEquals(2L, item.productId()),

                () -> assertEquals("TS-001", item.sku()),

                () -> assertEquals(200, item.stock()),

                () -> assertEquals(40, item.reserved()),

                () -> assertEquals(
                        160,
                        item.availableQuantity()
                )

        );

        verify(inventoryItemRepository)
                .findAllWithDetails();

        verifyNoInteractions(
                warehouseRepository,
                productRepository
        );
    }

    @Test
    void shouldReturnInventoryForSelectedWarehouse() {

        when(inventoryItemRepository
                .findByWarehouseIdWithDetails(1L))
                .thenReturn(List.of(inventory));

        List<InventoryItemDto> result =
                inventoryService.getInventory(1L);

        assertEquals(1, result.size());

        assertEquals(
                1L,
                result.getFirst().warehouseId()
        );

        verify(inventoryItemRepository)
                .findByWarehouseIdWithDetails(1L);

        verify(inventoryItemRepository, never())
                .findAllWithDetails();
    }

    @Test
    void shouldReceiveStockUpToWarehouseCapacity() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .getTotalStockByWarehouseId(1L))
                .thenReturn(450L);

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.of(inventory));

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        50
                );

        InventoryItemDto result =
                inventoryService.receive(request);

        assertAll(

                () -> assertEquals(250, result.stock()),

                () -> assertEquals(40, result.reserved()),

                () -> assertEquals(
                        210,
                        result.availableQuantity()
                ),

                () -> assertEquals(
                        250,
                        inventory.getStock()
                )

        );

        InOrder inOrder = inOrder(

                warehouseRepository,

                productRepository,

                inventoryItemRepository

        );

        inOrder.verify(warehouseRepository)
                .findByIdForUpdate(1L);

        inOrder.verify(productRepository)
                .findById(2L);

        inOrder.verify(inventoryItemRepository)
                .getTotalStockByWarehouseId(1L);

        inOrder.verify(inventoryItemRepository)
                .findByWarehouse_IdAndProduct_Id(1L, 2L);

        verify(inventoryItemRepository, never())
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldCreateInventoryWhenProductIsNotStocked() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .getTotalStockByWarehouseId(1L))
                .thenReturn(300L);

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.empty());

        when(inventoryItemRepository
                .save(any(InventoryItem.class)))
                .thenAnswer(invocation -> {

                    InventoryItem item =
                            invocation.getArgument(0);

                    return TestEntities.withId(
                            item,
                            11L
                    );
                });

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        20
                );

        InventoryItemDto result =
                inventoryService.receive(request);

        assertAll(

                () -> assertEquals(11L, result.id()),

                () -> assertEquals(1L, result.warehouseId()),

                () -> assertEquals(2L, result.productId()),

                () -> assertEquals(20, result.stock()),

                () -> assertEquals(0, result.reserved()),

                () -> assertEquals(
                        20,
                        result.availableQuantity()
                )

        );

        verify(inventoryItemRepository)
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldRejectReceiveAboveWarehouseCapacity() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .getTotalStockByWarehouseId(1L))
                .thenReturn(450L);

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        51
                );

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> inventoryService.receive(request)

                );

        assertEquals(

                "Insufficient warehouse capacity.",

                exception.getMessage()

        );

        verify(inventoryItemRepository, never())
                .findByWarehouse_IdAndProduct_Id(
                        anyLong(),
                        anyLong()
                );

        verify(inventoryItemRepository, never())
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldIssueAllAvailableStock() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.of(inventory));

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        160
                );

        InventoryItemDto result =
                inventoryService.issue(request);

        assertAll(

                () -> assertEquals(40, result.stock()),

                () -> assertEquals(40, result.reserved()),

                () -> assertEquals(
                        0,
                        result.availableQuantity()
                )

        );

        verify(inventoryItemRepository, never())
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldRejectIssueAboveAvailableStock() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.of(inventory));

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        161
                );

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> inventoryService.issue(request)

                );

        assertEquals(

                "Insufficient available stock.",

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

        verify(inventoryItemRepository, never())
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldRejectIssueOfUnstockedProduct() {

        stubWarehouseAndProduct();

        when(inventoryItemRepository
                .findByWarehouse_IdAndProduct_Id(1L, 2L))
                .thenReturn(Optional.empty());

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> inventoryService.issue(

                                new InventoryOperationRequest(
                                        1L,
                                        2L,
                                        10
                                )

                        )

                );

        assertEquals(

                "Product is not stocked in this warehouse.",

                exception.getMessage()

        );

        verify(inventoryItemRepository, never())
                .save(any(InventoryItem.class));
    }

    @Test
    void shouldRejectOperationForMissingWarehouse() {

        when(warehouseRepository.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(

                        ResponseStatusException.class,

                        () -> inventoryService.receive(

                                new InventoryOperationRequest(
                                        99L,
                                        2L,
                                        20
                                )

                        )

                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                productRepository,
                inventoryItemRepository
        );
    }

    @Test
    void shouldRejectOperationForMissingProduct() {

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(

                        ResponseStatusException.class,

                        () -> inventoryService.receive(

                                new InventoryOperationRequest(
                                        1L,
                                        99L,
                                        20
                                )

                        )

                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(inventoryItemRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldRejectInvalidQuantity(Integer quantity) {

        InventoryOperationRequest request =
                new InventoryOperationRequest(
                        1L,
                        2L,
                        quantity
                );

        assertAll(

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventoryService.receive(request)

                ),

                () -> assertThrows(

                        IllegalArgumentException.class,

                        () -> inventoryService.issue(request)

                )

        );

        verifyNoInteractions(

                warehouseRepository,

                productRepository,

                inventoryItemRepository

        );
    }

    @Test
    void shouldPropagateRepositoryFailure() {

        when(inventoryItemRepository.findAllWithDetails())
                .thenThrow(

                        new DataAccessResourceFailureException(
                                "Database unavailable"
                        )

                );

        assertThrows(

                DataAccessResourceFailureException.class,

                () -> inventoryService.getInventory(null)

        );
    }
}