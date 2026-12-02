package com.logisticsflow.controller;

import com.logisticsflow.dto.InventoryItemDto;
import com.logisticsflow.dto.InventoryOperationRequest;
import com.logisticsflow.service.InventoryService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService
    ) {

        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryItemDto> getInventory(
            @RequestParam(
                    name = "warehouseId",
                    required = false
            ) Long warehouseId
    ) {

        return inventoryService.getInventory(
                warehouseId
        );
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping("/receive")
    public InventoryItemDto receive(
            @RequestBody InventoryOperationRequest request
    ) {

        return inventoryService.receive(request);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping("/issue")
    public InventoryItemDto issue(
            @RequestBody InventoryOperationRequest request
    ) {

        return inventoryService.issue(request);
    }
}