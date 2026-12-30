package com.ecommerce.cart.dto;

import java.math.BigDecimal;

/** {@code available} vaut false si le produit est désactivé ou si le stock ne couvre plus la quantité. */
public record CartItemResponse(Long id, Long productId, String productName, String imageUrl, BigDecimal unitPrice,
		int quantity, BigDecimal subtotal, int availableStock, boolean available) {
}
