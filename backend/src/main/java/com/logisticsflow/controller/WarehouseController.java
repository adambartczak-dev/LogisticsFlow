package com.logisticsflow.controller;

import com.logisticsflow.dto.CreateWarehouseRequest;
import com.logisticsflow.dto.UpdateWarehouseRequest;
import com.logisticsflow.dto.WarehouseDto;
import com.logisticsflow.dto.WarehouseSummaryDto;
import com.logisticsflow.model.Warehouse;
import com.logisticsflow.service.WarehouseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(
            WarehouseService warehouseService
    ) {

        this.warehouseService = warehouseService;
    }

    @GetMapping
    public List<WarehouseDto> getAllWarehouses(
            @RequestParam(
                    name = "minimumCapacity",
                    required = false
            ) Integer minimumCapacity
    ) {

        List<Warehouse> warehouses;

        if (minimumCapacity == null) {

            warehouses =
                    warehouseService.getAllWarehouses();

        } else {

            warehouses = warehouseService
                    .getWarehousesByMinimumCapacity(
                            minimumCapacity
                    );
        }

        return warehouses.stream()
                .map(WarehouseDto::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseDto> getWarehouseById(
            @PathVariable("id") Long id
    ) {

        WarehouseDto warehouseDto = warehouseService
                .getWarehouseById(id)
                .map(WarehouseDto::from)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Warehouse not found with ID: " + id
                        )
                );

        return ResponseEntity.ok(warehouseDto);
    }

    @GetMapping("/by-code/{code}")
    public ResponseEntity<WarehouseDto> getWarehouseByCode(
            @PathVariable("code") String code
    ) {

        WarehouseDto warehouseDto = warehouseService
                .getWarehouseByCode(code)
                .map(WarehouseDto::from)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Warehouse not found with code: " + code
                        )
                );

        return ResponseEntity.ok(warehouseDto);
    }

    @GetMapping("/summary")
    public WarehouseSummaryDto getWarehouseSummary() {

        return warehouseService.getWarehouseSummary();
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping
    public ResponseEntity<WarehouseDto> createWarehouse(
            @RequestBody CreateWarehouseRequest request
    ) {

        WarehouseDto warehouseDto =
                warehouseService.createWarehouse(request);

        URI location = URI.create(
                "/api/warehouses/" + warehouseDto.id()
        );

        return ResponseEntity
                .created(location)
                .body(warehouseDto);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PutMapping("/{id}")
    public ResponseEntity<WarehouseDto> updateWarehouse(
            @PathVariable("id") Long id,
            @RequestBody UpdateWarehouseRequest request
    ) {

        WarehouseDto warehouseDto =
                warehouseService.updateWarehouse(id, request);

        return ResponseEntity.ok(warehouseDto);
    }
}