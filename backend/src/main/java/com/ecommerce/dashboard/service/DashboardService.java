package com.ecommerce.dashboard.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.config.AppProperties;
import com.ecommerce.dashboard.dto.DashboardSummaryResponse;
import com.ecommerce.dashboard.dto.DashboardSummaryResponse.DailyOrders;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.support.entity.TicketStatus;
import com.ecommerce.support.repository.SupportTicketRepository;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {

	private static final int CHART_DAYS = 7;
	private static final Set<TicketStatus> UNRESOLVED = Set.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS,
			TicketStatus.WAITING_FOR_CUSTOMER);

	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final OrderRepository orderRepository;
	private final SupportTicketRepository ticketRepository;
	private final int lowStockThreshold;

	public DashboardService(ProductRepository productRepository, UserRepository userRepository,
			OrderRepository orderRepository, SupportTicketRepository ticketRepository, AppProperties properties) {
		this.productRepository = productRepository;
		this.userRepository = userRepository;
		this.orderRepository = orderRepository;
		this.ticketRepository = ticketRepository;
		this.lowStockThreshold = properties.lowStockThreshold();
	}

	public DashboardSummaryResponse getSummary() {
		Map<OrderStatus, Long> ordersByStatus = countOrdersByStatus();
		long totalOrders = ordersByStatus.values().stream().mapToLong(Long::longValue).sum();
		var lowStock = productRepository
				.findByStockQuantityLessThanEqualOrderByStockQuantityAscIdAsc(lowStockThreshold).stream()
				.map(ProductMapper::toResponse).toList();
		return new DashboardSummaryResponse(productRepository.count(), userRepository.countByRole(Role.CUSTOMER),
				totalOrders, orderRepository.sumTotalByStatus(OrderStatus.DELIVERED),
				ticketRepository.countByStatusIn(UNRESOLVED), ordersByStatus, countOrdersPerDay(), lowStock);
	}

	/** Tous les statuts sont présents, même à zéro. */
	private Map<OrderStatus, Long> countOrdersByStatus() {
		Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
		for (OrderStatus status : OrderStatus.values()) {
			counts.put(status, 0L);
		}
		orderRepository.countByStatus().forEach(row -> counts.put(row.getStatus(), row.getTotal()));
		return counts;
	}

	private List<DailyOrders> countOrdersPerDay() {
		LocalDate firstDay = LocalDate.now().minusDays(CHART_DAYS - 1L);
		Map<LocalDate, Long> counts = orderRepository.findCreationDatesSince(firstDay.atStartOfDay()).stream()
				.collect(Collectors.groupingBy(LocalDateTime::toLocalDate, Collectors.counting()));
		return firstDay.datesUntil(firstDay.plusDays(CHART_DAYS))
				.map(day -> new DailyOrders(day, counts.getOrDefault(day, 0L))).toList();
	}
}
