package com.legacy.ordermanagement.dto.response;

/**
 * Response DTO for authentication containing the JWT token.
 */
public record AuthResponse(
        String token,
        String type,
        Long expiresIn
) {
    public AuthResponse(String token) {
        this(token, "Bearer", 86400000L);
    }
}
