package com.ecommerce.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequest(@NotNull(message = "Le produit est obligatoire") Long productId,
		@NotNull(message = "La quantité est obligatoire") @Positive(message = "La quantité doit être positive") @Max(value = 10000, message = "Quantité trop élevée") Integer quantity) {
}
