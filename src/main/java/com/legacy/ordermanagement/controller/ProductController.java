package com.legacy.ordermanagement.controller;

import com.legacy.ordermanagement.dto.request.ProductRequest;
import com.legacy.ordermanagement.dto.response.ProductResponse;
import com.legacy.ordermanagement.entity.Product;
import com.legacy.ordermanagement.exception.InsufficientStockException;
import com.legacy.ordermanagement.mapper.ProductMapper;
import com.legacy.ordermanagement.repository.ProductRepository;
import com.legacy.ordermanagement.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for product CRUD operations.
 * Note: some stock check logic lives here instead of the service layer (legacy).
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product catalog management")
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    public ProductController(ProductService productService, ProductRepository productRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    @GetMapping
    @Operation(summary = "List all products")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ProductMapper.toResponse(product));
    }

    @GetMapping("/{id}/stock")
    @Operation(summary = "Check stock availability for a product")
    public ResponseEntity<Map<String, Object>> checkStock(@PathVariable Long id,
                                                          @RequestParam(required = false, defaultValue = "1") Integer quantity) {
        // Legacy: business logic leaked into controller
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        boolean available = product.getStockQty() >= quantity;
        Map<String, Object> result = Map.of(
                "productId", product.getId(),
                "name", product.getName(),
                "availableStock", product.getStockQty(),
                "requestedQuantity", quantity,
                "available", available
        );
        if (!available) {
            throw new InsufficientStockException(product.getName(), product.getStockQty(), quantity);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
