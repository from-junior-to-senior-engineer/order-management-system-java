package com.legacy.ordermanagement.service;

import com.legacy.ordermanagement.dto.request.ProductRequest;
import com.legacy.ordermanagement.dto.response.ProductResponse;
import com.legacy.ordermanagement.entity.Product;
import com.legacy.ordermanagement.mapper.ProductMapper;
import com.legacy.ordermanagement.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing products and stock.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Returns all products in the catalog.
     */
    @Transactional
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    /**
     * Finds a product by ID. Returns null if not found.
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    /**
     * Creates a new product from the given request.
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQty(request.stockQty());
        Product saved = productRepository.save(product);
        return ProductMapper.toResponse(saved);
    }

    /**
     * Updates an existing product with data from the request.
     */
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);
        if (product == null) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQty(request.stockQty());
        Product updated = productRepository.save(product);
        return ProductMapper.toResponse(updated);
    }

    /**
     * Deletes a product by ID.
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        if (product == null) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.delete(product);
    }

    /**
     * Decreases stock for a product by the given quantity.
     * Caller must ensure stock is sufficient.
     */
    @Transactional
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setStockQty(product.getStockQty() - quantity);
            productRepository.save(product);
        }
    }
}
