package com.legacy.ordermanagement.mapper;

import com.legacy.ordermanagement.dto.response.OrderResponse;
import com.legacy.ordermanagement.entity.Order;

/**
 * Mapper for converting between Order entities and DTOs.
 */
public class OrderMapper {

    private OrderMapper() {}

    /**
     * Converts an Order entity to an OrderResponse DTO.
     */
    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName(),
                order.getStatus().name(),
                order.getTotalAmount(),
                order.getItems().stream().map(item -> new OrderResponse.OrderItemDto(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                )).toList(),
                order.getCreatedAt()
        );
    }
}
