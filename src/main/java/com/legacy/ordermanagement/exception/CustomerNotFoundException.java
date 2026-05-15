package com.legacy.ordermanagement.exception;

/**
 * Thrown when a customer cannot be found by its ID.
 */
public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(Long id) {
        super("Customer not found with id: " + id);
    }
}
