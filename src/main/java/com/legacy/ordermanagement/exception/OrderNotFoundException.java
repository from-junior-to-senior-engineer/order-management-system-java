package com.legacy.ordermanagement.exception;

/**
 * Thrown when an order cannot be found by its ID.
 */
public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) {
        super("Order not found with id: " + id);
    }
}
