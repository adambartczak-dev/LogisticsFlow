package com.logisticsflow.controller;

import com.logisticsflow.dto.CreateShipmentRequest;
import com.logisticsflow.dto.ShipmentDto;
import com.logisticsflow.service.ShipmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(
            ShipmentService shipmentService
    ) {

        this.shipmentService = shipmentService;
    }

    @GetMapping
    public List<ShipmentDto> getAllShipments() {

        return shipmentService.getAllShipments();
    }

    @GetMapping("/{id}")
    public ShipmentDto getShipmentById(
            @PathVariable("id") Long id
    ) {

        return shipmentService.getShipmentById(id);
    }

    @GetMapping("/by-tracking/{trackingNumber}")
    public ShipmentDto getByTrackingNumber(
            @PathVariable("trackingNumber")
            String trackingNumber
    ) {

        return shipmentService
                .getByTrackingNumber(trackingNumber);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping
    public ResponseEntity<ShipmentDto> createShipment(
            @RequestBody CreateShipmentRequest request
    ) {

        ShipmentDto shipment =
                shipmentService.createShipment(request);

        URI location = URI.create(
                "/api/shipments/" + shipment.id()
        );

        return ResponseEntity
                .created(location)
                .body(shipment);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping("/{id}/refresh-status")
    public ShipmentDto refreshStatus(
            @PathVariable("id") Long id
    ) {

        return shipmentService.refreshStatus(id);
    }
}