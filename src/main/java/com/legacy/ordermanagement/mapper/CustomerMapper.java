package com.legacy.ordermanagement.mapper;

import com.legacy.ordermanagement.dto.response.CustomerResponse;
import com.legacy.ordermanagement.entity.Customer;

/**
 * Mapper for converting between Customer entities and DTOs.
 */
public class CustomerMapper {

    private CustomerMapper() {}

    /**
     * Converts a Customer entity to a CustomerResponse DTO.
     */
    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCreatedAt()
        );
    }
}
