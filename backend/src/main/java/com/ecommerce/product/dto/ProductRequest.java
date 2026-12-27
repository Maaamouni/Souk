package com.ecommerce.product.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
		@NotBlank(message = "Le nom est obligatoire") @Size(max = 120, message = "120 caractères maximum") String name,
		@NotBlank(message = "La description est obligatoire") @Size(max = 5000, message = "5000 caractères maximum") String description,
		@NotNull(message = "Le prix est obligatoire") @DecimalMin(value = "0.01", message = "Le prix doit être positif") @Digits(integer = 8, fraction = 2, message = "2 décimales maximum") BigDecimal price,
		@Size(max = 500, message = "500 caractères maximum") @Pattern(regexp = "^$|^(https?://|/)\\S+$", message = "L'adresse doit commencer par http://, https:// ou /") String imageUrl,
		@NotNull(message = "Le stock est obligatoire") @PositiveOrZero(message = "Le stock ne peut pas être négatif") Integer stockQuantity,
		@NotNull(message = "L'état est obligatoire") Boolean active) {
}
