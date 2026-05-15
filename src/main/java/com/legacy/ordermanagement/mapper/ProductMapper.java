package com.legacy.ordermanagement.mapper;

import com.legacy.ordermanagement.dto.response.ProductResponse;
import com.legacy.ordermanagement.entity.Product;

/**
 * Mapper for converting between Product entities and DTOs.
 */
public class ProductMapper {

    private ProductMapper() {}

    /**
     * Converts a Product entity to a ProductResponse DTO.
     */
    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQty(),
                product.getCreatedAt()
        );
    }
}
