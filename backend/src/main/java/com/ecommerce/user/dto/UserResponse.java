package com.ecommerce.user.dto;

import java.time.LocalDateTime;

import com.ecommerce.user.entity.Role;

/** Vue publique d'un compte. Le hash du mot de passe n'y figure jamais. */
public record UserResponse(Long id, String firstName, String lastName, String email, Role role, boolean active,
		LocalDateTime createdAt) {
}
