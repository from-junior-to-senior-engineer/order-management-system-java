package com.legacy.ordermanagement.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for order details.
 */
public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        String status,
        BigDecimal totalAmount,
        List<OrderItemDto> items,
        LocalDateTime createdAt
) {
    public record OrderItemDto(
            Long id,
            Long productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice
    ) {}
}
