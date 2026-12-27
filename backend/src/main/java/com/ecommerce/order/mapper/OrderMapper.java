package com.ecommerce.order.mapper;

import java.util.List;

import com.ecommerce.order.dto.OrderHistoryResponse;
import com.ecommerce.order.dto.OrderItemResponse;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.OrderSummaryResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.user.entity.User;

public final class OrderMapper {

	private OrderMapper() {
	}

	public static OrderSummaryResponse toSummary(Order order) {
		return new OrderSummaryResponse(order.getId(), order.getReference(), order.getStatus(), order.getTotalAmount(),
				order.getCreatedAt(), order.getCustomer().getFullName(), toItems(order));
	}

	public static OrderResponse toResponse(Order order) {
		User customer = order.getCustomer();
		List<OrderHistoryResponse> history = order.getHistory().stream()
				.map(entry -> new OrderHistoryResponse(entry.getPreviousStatus(), entry.getNewStatus(),
						entry.getChangedBy().getRole(), entry.getChangedAt()))
				.toList();
		return new OrderResponse(order.getId(), order.getReference(), order.getStatus(),
				order.getStatus().nextStatuses().stream().sorted().toList(), order.getTotalAmount(),
				order.getShippingAddress(), order.getShippingCity(), order.getShippingPostalCode(),
				order.getShippingCountry(), order.getCreatedAt(), customer.getId(), customer.getFullName(),
				customer.getEmail(), toItems(order), history);
	}

	private static List<OrderItemResponse> toItems(Order order) {
		return order.getItems().stream().map(OrderMapper::toItem).toList();
	}

	private static OrderItemResponse toItem(OrderItem item) {
		Long productId = item.getProduct() == null ? null : item.getProduct().getId();
		return new OrderItemResponse(item.getId(), productId, item.getProductNameSnapshot(),
				item.getUnitPriceSnapshot(), item.getQuantity(), item.getSubtotal());
	}
}
