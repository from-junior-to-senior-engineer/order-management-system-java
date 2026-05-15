package com.legacy.ordermanagement.repository;

import com.legacy.ordermanagement.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Product entities.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByStockQtyLessThan(Integer threshold);
}
