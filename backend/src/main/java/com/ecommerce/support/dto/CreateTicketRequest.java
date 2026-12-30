package com.ecommerce.support.dto;

import com.ecommerce.support.entity.TicketCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code orderId} est facultatif. */
public record CreateTicketRequest(
		@NotBlank(message = "Le sujet est obligatoire") @Size(max = 150, message = "150 caractères maximum") String subject,
		@NotNull(message = "La catégorie est obligatoire") TicketCategory category,
		@NotBlank(message = "Le message est obligatoire") @Size(max = 5000, message = "5000 caractères maximum") String message,
		Long orderId) {
}
