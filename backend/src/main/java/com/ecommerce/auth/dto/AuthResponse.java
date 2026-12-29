package com.ecommerce.auth.dto;

import com.ecommerce.user.dto.UserResponse;

public record AuthResponse(String token, long expiresInSeconds, UserResponse user) {
}
