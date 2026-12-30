package com.ecommerce.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.product.dto.ProductResponse;

/** {@code totalRevenue} ne compte que les commandes livrées, donc payées. */
public record DashboardSummaryResponse(long totalProducts, long totalCustomers, long totalOrders,
		BigDecimal totalRevenue, long openTickets, Map<OrderStatus, Long> ordersByStatus,
		List<DailyOrders> ordersPerDay, List<ProductResponse> lowStockProducts) {

	public record DailyOrders(LocalDate day, long count) {
	}
}
