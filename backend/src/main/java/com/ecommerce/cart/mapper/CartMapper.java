package com.ecommerce.cart.mapper;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce.cart.dto.CartItemResponse;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.product.entity.Product;

public final class CartMapper {

	private CartMapper() {
	}

	public static CartResponse toResponse(List<CartItem> cartItems) {
		List<CartItemResponse> items = cartItems.stream().map(CartMapper::toItemResponse).toList();
		int totalQuantity = items.stream().mapToInt(CartItemResponse::quantity).sum();
		BigDecimal totalAmount = items.stream().map(CartItemResponse::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new CartResponse(items, totalQuantity, totalAmount);
	}

	private static CartItemResponse toItemResponse(CartItem item) {
		Product product = item.getProduct();
		int stock = product.getStockQuantity();
		return new CartItemResponse(item.getId(), product.getId(), product.getName(), product.getImageUrl(),
				product.getPrice(), item.getQuantity(), product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())),
				stock, product.isActive() && item.getQuantity() <= stock);
	}
}
