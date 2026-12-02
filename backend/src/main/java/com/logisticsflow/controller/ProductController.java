package com.logisticsflow.controller;

import com.logisticsflow.dto.CreateProductRequest;
import com.logisticsflow.dto.ProductDto;
import com.logisticsflow.dto.UpdateProductRequest;
import com.logisticsflow.service.ProductService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService
    ) {

        this.productService = productService;
    }

    @GetMapping
    public List<ProductDto> getAllProducts() {

        return productService.getAllProducts();
    }

    @GetMapping("/by-sku/{sku}")
    public ResponseEntity<ProductDto> getProductBySku(
            @PathVariable("sku") String sku
    ) {

        ProductDto productDto = productService
                .getProductBySku(sku)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with SKU: " + sku
                        )
                );

        return ResponseEntity.ok(productDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(
            @PathVariable("id") Long id
    ) {

        ProductDto productDto = productService
                .getProductById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with ID: " + id
                        )
                );

        return ResponseEntity.ok(productDto);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody CreateProductRequest request
    ) {

        ProductDto productDto =
                productService.createProduct(request);

        URI location = URI.create(
                "/api/products/" + productDto.id()
        );

        return ResponseEntity
                .created(location)
                .body(productDto);
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody UpdateProductRequest request
    ) {

        ProductDto productDto =
                productService.updateProduct(id, request);

        return ResponseEntity.ok(productDto);
    }
}