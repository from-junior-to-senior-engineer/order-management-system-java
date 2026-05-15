package com.legacy.ordermanagement.dto.response;

import java.time.LocalDateTime;

/**
 * Response DTO for customer details.
 */
public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String address,
        LocalDateTime createdAt
) {}
