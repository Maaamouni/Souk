package com.ecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.ecommerce.order.entity.OrderStatus;

class OrderStatusTest {

	@ParameterizedTest
	@CsvSource({ "PENDING,CONFIRMED,true", "PENDING,CANCELLED,true", "PENDING,SHIPPED,false", "PENDING,PENDING,false",
			"CONFIRMED,PROCESSING,true", "CONFIRMED,PENDING,false", "PROCESSING,SHIPPED,true",
			"PROCESSING,CANCELLED,true", "SHIPPED,DELIVERED,true", "SHIPPED,CANCELLED,false",
			"DELIVERED,CANCELLED,false", "CANCELLED,PENDING,false" })
	void onlyListedTransitionsAreAllowed(OrderStatus from, OrderStatus to, boolean allowed) {
		assertThat(from.canChangeTo(to)).isEqualTo(allowed);
	}
}
