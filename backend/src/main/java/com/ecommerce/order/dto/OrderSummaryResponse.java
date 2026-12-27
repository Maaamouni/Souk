package com.ecommerce.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.order.entity.OrderStatus;

/** Ligne d'une liste de commandes. */
public record OrderSummaryResponse(Long id, String reference, OrderStatus status, BigDecimal totalAmount,
		LocalDateTime createdAt, String customerName, List<OrderItemResponse> items) {
}
