package com.legacy.ordermanagement.repository;

import com.legacy.ordermanagement.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for Customer entities.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByEmail(String email);

    List<Customer> findByLastName(String lastName);
}
