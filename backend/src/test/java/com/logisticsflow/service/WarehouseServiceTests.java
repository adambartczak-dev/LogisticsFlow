package com.logisticsflow.service;

import com.logisticsflow.dto.CreateWarehouseRequest;
import com.logisticsflow.dto.UpdateWarehouseRequest;
import com.logisticsflow.dto.WarehouseDto;
import com.logisticsflow.dto.WarehouseSummaryDto;

import com.logisticsflow.exception.BusinessConflictException;

import com.logisticsflow.model.Warehouse;

import com.logisticsflow.repository.InventoryItemRepository;
import com.logisticsflow.repository.WarehouseRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Warehouse service unit tests")
class WarehouseServiceTests {

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @InjectMocks
    private WarehouseService warehouseService;

    @Captor
    private ArgumentCaptor<Warehouse> warehouseCaptor;

    @Test
    void shouldCreateWarehouseWithNormalizedValues() {

        // Arrange

        CreateWarehouseRequest request =
                new CreateWarehouseRequest(
                        " WH-002 ",
                        " Warsaw Warehouse ",
                        1000
                );

        when(warehouseRepository.findByCode("WH-002"))
                .thenReturn(Optional.empty());

        when(warehouseRepository.save(any(Warehouse.class)))
                .thenAnswer(invocation -> {

                    Warehouse warehouse =
                            invocation.getArgument(0);

                    return TestEntities.withId(
                            warehouse,
                            2L
                    );
                });

        // Act

        WarehouseDto result =
                warehouseService.createWarehouse(request);

        // Assert

        assertAll(

                () -> assertEquals(2L, result.id()),

                () -> assertEquals("WH-002", result.code()),

                () -> assertEquals(
                        "Warsaw Warehouse",
                        result.name()
                ),

                () -> assertEquals(1000, result.capacity())

        );

        verify(warehouseRepository)
                .findByCode("WH-002");

        verify(warehouseRepository)
                .save(warehouseCaptor.capture());

        Warehouse savedWarehouse =
                warehouseCaptor.getValue();

        assertAll(

                () -> assertEquals(
                        "WH-002",
                        savedWarehouse.getCode()
                ),

                () -> assertEquals(
                        "Warsaw Warehouse",
                        savedWarehouse.getName()
                ),

                () -> assertEquals(
                        1000,
                        savedWarehouse.getCapacity()
                )

        );
    }

    @Test
    void shouldRejectDuplicateWarehouseCode() {

        Warehouse existingWarehouse =
                TestEntities.warehouse();

        CreateWarehouseRequest request =
                new CreateWarehouseRequest(
                        "WH-001",
                        "Duplicate Warehouse",
                        300
                );

        when(warehouseRepository.findByCode("WH-001"))
                .thenReturn(Optional.of(existingWarehouse));

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> warehouseService
                                .createWarehouse(request)

                );

        assertEquals(
                "Warehouse code already exists.",
                exception.getMessage()
        );

        verify(warehouseRepository, never())
                .save(any(Warehouse.class));

        verifyNoInteractions(inventoryItemRepository);
    }

    @Test
    void shouldRejectMissingCapacityBeforeRepositoryAccess() {

        CreateWarehouseRequest request =
                new CreateWarehouseRequest(
                        "WH-002",
                        "Warsaw Warehouse",
                        null
                );

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> warehouseService
                                .createWarehouse(request)

                );

        assertEquals(
                "Warehouse capacity is required.",
                exception.getMessage()
        );

        verifyNoInteractions(
                warehouseRepository,
                inventoryItemRepository
        );
    }

    @Test
    void shouldUpdateWarehouseWhenCapacityIsSufficient() {

        Warehouse warehouse = spy(
                new Warehouse(
                        "WH-001",
                        "Poznan Warehouse",
                        500
                )
        );

        doReturn(1L)
                .when(warehouse)
                .getId();

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(inventoryItemRepository
                .getTotalStockByWarehouseId(1L))
                .thenReturn(300L);

        UpdateWarehouseRequest request =
                new UpdateWarehouseRequest(
                        " Updated Warehouse ",
                        300
                );

        WarehouseDto result =
                warehouseService.updateWarehouse(
                        1L,
                        request
                );

        assertAll(

                () -> assertEquals(1L, result.id()),

                () -> assertEquals(
                        "Updated Warehouse",
                        result.name()
                ),

                () -> assertEquals(300, result.capacity()),

                () -> assertEquals(
                        300,
                        warehouse.getCapacity()
                )

        );

        verify(warehouse)
                .updateDetails(" Updated Warehouse ", 300);

        verify(warehouseRepository)
                .findByIdForUpdate(1L);

        verify(warehouseRepository, never())
                .save(any(Warehouse.class));
    }

    @Test
    void shouldRejectCapacityBelowCurrentStock() {

        Warehouse warehouse =
                spy(TestEntities.warehouse());

        when(warehouseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(warehouse));

        when(inventoryItemRepository
                .getTotalStockByWarehouseId(1L))
                .thenReturn(300L);

        UpdateWarehouseRequest request =
                new UpdateWarehouseRequest(
                        "Updated Warehouse",
                        299
                );

        BusinessConflictException exception =
                assertThrows(

                        BusinessConflictException.class,

                        () -> warehouseService
                                .updateWarehouse(1L, request)

                );

        assertEquals(

                "Warehouse capacity cannot be lower than current stock.",

                exception.getMessage()

        );

        assertAll(

                () -> assertEquals(
                        "Poznan Warehouse",
                        warehouse.getName()
                ),

                () -> assertEquals(
                        500,
                        warehouse.getCapacity()
                )

        );

        verify(warehouse, never())
                .updateDetails(anyString(), anyInt());
    }

    @Test
    void shouldRejectUpdateOfMissingWarehouse() {

        when(warehouseRepository.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        UpdateWarehouseRequest request =
                new UpdateWarehouseRequest(
                        "Updated Warehouse",
                        300
                );

        ResponseStatusException exception =
                assertThrows(

                        ResponseStatusException.class,

                        () -> warehouseService
                                .updateWarehouse(99L, request)

                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(inventoryItemRepository);
    }

    @Test
    void shouldNormalizeWarehouseCodeBeforeSearch() {

        Warehouse warehouse =
                TestEntities.warehouse();

        when(warehouseRepository.findByCode("WH-001"))
                .thenReturn(Optional.of(warehouse));

        Optional<Warehouse> result =
                warehouseService.getWarehouseByCode(
                        " WH-001 "
                );

        assertSame(
                warehouse,
                result.orElseThrow()
        );

        verify(warehouseRepository)
                .findByCode("WH-001");
    }

    @Test
    void shouldReturnWarehouseSummary() {

        WarehouseSummaryDto summary =
                new WarehouseSummaryDto(
                        3L,
                        2250L
                );

        when(warehouseRepository.getSummary())
                .thenReturn(summary);

        WarehouseSummaryDto result =
                warehouseService.getWarehouseSummary();

        assertAll(

                () -> assertEquals(
                        3L,
                        result.warehouseCount()
                ),

                () -> assertEquals(
                        2250L,
                        result.totalCapacity()
                )

        );

        verify(warehouseRepository).getSummary();
    }
}