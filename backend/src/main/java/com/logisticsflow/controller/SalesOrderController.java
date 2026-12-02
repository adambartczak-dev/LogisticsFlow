package com.logisticsflow.controller;

import com.logisticsflow.dto.CreateOrderRequest;
import com.logisticsflow.dto.SalesOrderDto;
import com.logisticsflow.service.SalesOrderService;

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
@RequestMapping("/api/orders")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    public SalesOrderController(
            SalesOrderService salesOrderService
    ) {

        this.salesOrderService = salesOrderService;
    }

    @GetMapping
    public List<SalesOrderDto> getAllOrders() {

        return salesOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public SalesOrderDto getOrderById(
            @PathVariable("id") Long id
    ) {

        return salesOrderService.getOrderById(id);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping
    public ResponseEntity<SalesOrderDto> createOrder(
            @RequestBody CreateOrderRequest request
    ) {

        SalesOrderDto orderDto =
                salesOrderService.createOrder(request);

        URI location = URI.create(
                "/api/orders/" + orderDto.id()
        );

        return ResponseEntity
                .created(location)
                .body(orderDto);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping("/{id}/cancel")
    public SalesOrderDto cancelOrder(
            @PathVariable("id") Long id
    ) {

        return salesOrderService.cancelOrder(id);
    }
}