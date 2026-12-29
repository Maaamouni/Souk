package com.ecommerce.security;

import com.ecommerce.user.entity.Role;

/** Utilisateur connecté, injecté dans les controllers avec {@code @AuthenticationPrincipal}. */
public record AuthenticatedUser(Long id, String email, Role role) {
}
