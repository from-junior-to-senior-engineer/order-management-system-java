package com.legacy.ordermanagement.exception;

/**
 * Thrown when product stock is insufficient for the requested quantity.
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, Integer available, Integer requested) {
        super("Insufficient stock for product '" + productName + "': "
                + available + " available, " + requested + " requested");
    }
}
