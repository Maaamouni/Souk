package com.ecommerce.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.order.entity.OrderStatus;

/** Détail complet. {@code nextStatuses} indique à l'écran admin les transitions permises. */
public record OrderResponse(Long id, String reference, OrderStatus status, List<OrderStatus> nextStatuses,
		BigDecimal totalAmount, String shippingAddress, String shippingCity, String shippingPostalCode,
		String shippingCountry, LocalDateTime createdAt, Long customerId, String customerName, String customerEmail,
		List<OrderItemResponse> items, List<OrderHistoryResponse> history) {
}
