package com.ecommerce.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.ecommerce.TestData;
import com.ecommerce.config.AppProperties;
import com.ecommerce.dashboard.service.DashboardService;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.OrderRepository.StatusCount;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.support.repository.SupportTicketRepository;
import com.ecommerce.user.repository.UserRepository;

class DashboardServiceTest {

	@Test
	void summaryFillsMissingStatusesAndDays() {
		ProductRepository products = mock(ProductRepository.class);
		OrderRepository orders = mock(OrderRepository.class);
		StatusCount delivered = mock(StatusCount.class);
		when(delivered.getStatus()).thenReturn(OrderStatus.DELIVERED);
		when(delivered.getTotal()).thenReturn(3L);
		when(orders.countByStatus()).thenReturn(List.of(delivered));
		when(orders.sumTotalByStatus(OrderStatus.DELIVERED)).thenReturn(new BigDecimal("900.00"));
		when(orders.findCreationDatesSince(any())).thenReturn(List.of(LocalDateTime.now(), LocalDateTime.now()));
		when(products.findByStockQuantityLessThanEqualOrderByStockQuantityAscIdAsc(5))
				.thenReturn(List.of(TestData.product(1, "10.00", 2)));
		var service = new DashboardService(products, mock(UserRepository.class), orders,
				mock(SupportTicketRepository.class), new AppProperties(null, null, null, 5, false));

		var summary = service.getSummary();

		assertThat(summary.totalOrders()).isEqualTo(3);
		assertThat(summary.totalRevenue()).isEqualByComparingTo("900.00");
		assertThat(summary.ordersByStatus()).hasSize(6).containsEntry(OrderStatus.PENDING, 0L);
		assertThat(summary.ordersPerDay()).hasSize(7);
		assertThat(summary.ordersPerDay().getLast().day()).isEqualTo(LocalDate.now());
		assertThat(summary.ordersPerDay().getLast().count()).isEqualTo(2);
		assertThat(summary.lowStockProducts()).hasSize(1);
	}
}
