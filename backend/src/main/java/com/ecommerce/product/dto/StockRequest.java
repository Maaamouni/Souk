package com.ecommerce.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StockRequest(
		@NotNull(message = "Le stock est obligatoire") @PositiveOrZero(message = "Le stock ne peut pas être négatif") Integer stockQuantity) {
}
