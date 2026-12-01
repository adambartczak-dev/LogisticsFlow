package com.logisticsflow.service;

import com.logisticsflow.dto.CreateProductRequest;
import com.logisticsflow.dto.ProductDto;
import com.logisticsflow.dto.UpdateProductRequest;
import com.logisticsflow.exception.BusinessConflictException;
import com.logisticsflow.model.Product;
import com.logisticsflow.repository.ProductRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(
            ProductRepository productRepository
    ) {

        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {

        return productRepository
                .findAll(Sort.by("id"))
                .stream()
                .map(ProductDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProductDto> getProductBySku(
            String sku
    ) {

        if (sku == null || sku.isBlank()) {

            throw new IllegalArgumentException(
                    "Product SKU is required."
            );
        }

        return productRepository
                .findBySku(sku.trim())
                .map(ProductDto::from);
    }

    @Transactional(readOnly = true)
    public Optional<ProductDto> getProductById(
            Long id
    ) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Product ID must be positive."
            );
        }

        return productRepository
                .findById(id)
                .map(ProductDto::from);
    }

    @Transactional
    public ProductDto createProduct(
            CreateProductRequest request
    ) {

        Product product = new Product(
                request.sku(),
                request.name()
        );

        if (productRepository
                .findBySku(product.getSku())
                .isPresent()) {

            throw new BusinessConflictException(
                    "Product SKU already exists."
            );
        }

        Product savedProduct =
                productRepository.save(product);

        return ProductDto.from(savedProduct);
    }

    @Transactional
    public ProductDto updateProduct(
            Long id,
            UpdateProductRequest request
    ) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Product ID must be positive."
            );
        }

        Product product = productRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with ID: " + id
                        )
                );

        product.updateName(request.name());

        return ProductDto.from(product);
    }
}