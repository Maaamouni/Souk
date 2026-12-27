package com.ecommerce.order.dto;

import java.time.LocalDateTime;

import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.user.entity.Role;

public record OrderHistoryResponse(OrderStatus previousStatus, OrderStatus newStatus, Role changedByRole,
		LocalDateTime changedAt) {
}
