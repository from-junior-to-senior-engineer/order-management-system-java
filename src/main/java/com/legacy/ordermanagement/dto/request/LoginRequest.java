package com.legacy.ordermanagement.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for authentication login.
 */
public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password
) {}
