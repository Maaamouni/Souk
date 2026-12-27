package com.ecommerce.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Seulement l'adresse : produits, quantités et prix viennent du panier et de la base. */
public record CreateOrderRequest(
		@NotBlank(message = "L'adresse est obligatoire") @Size(max = 255, message = "255 caractères maximum") String shippingAddress,
		@NotBlank(message = "La ville est obligatoire") @Size(max = 100, message = "100 caractères maximum") String shippingCity,
		@NotBlank(message = "Le code postal est obligatoire") @Size(max = 20, message = "20 caractères maximum") String shippingPostalCode,
		@NotBlank(message = "Le pays est obligatoire") @Size(max = 100, message = "100 caractères maximum") String shippingCountry) {
}
