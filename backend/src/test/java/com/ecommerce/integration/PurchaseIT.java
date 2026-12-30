package com.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class PurchaseIT extends IntegrationTest {

	@Test
	void completePurchaseFromCartToDelivery() throws Exception {
		String customer = customerToken("sara@test.ma");
		String admin = adminToken();
		Long lamp = createProduct("Lampe", "100.00", 5);
		Long tea = createProduct("Théière", "19.99", 10);
		addToCart(customer, lamp, 2);
		addToCart(customer, tea, 3);
		get("/api/cart", customer).andExpect(jsonPath("$.totalAmount").value(259.97));

		post("/api/orders", customer, ADDRESS).andExpect(status().isCreated())
				.andExpect(jsonPath("$.reference", startsWith("CMD-")))
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.totalAmount").value(259.97));

		assertThat(stockOf(lamp)).isEqualTo(3);
		assertThat(stockOf(tea)).isEqualTo(7);
		get("/api/cart", customer).andExpect(jsonPath("$.items", hasSize(0)));

		for (String next : List.of("CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED")) {
			patch("/api/admin/orders/1/status", admin, "{\"status\":\"" + next + "\"}").andExpect(status().isOk());
		}
		get("/api/orders/my/1", customer).andExpect(jsonPath("$.status").value("DELIVERED"))
				.andExpect(jsonPath("$.history", hasSize(5)));
		get("/api/admin/dashboard/summary", admin).andExpect(jsonPath("$.totalRevenue").value(259.97))
				.andExpect(jsonPath("$.ordersByStatus.DELIVERED").value(1));
	}

	@Test
	void pastOrderSurvivesProductChangeAndDeletion() throws Exception {
		String customer = customerToken("sara@test.ma");
		String admin = adminToken();
		Long lamp = createProduct("Lampe", "100.00", 5);
		addToCart(customer, lamp, 1);
		post("/api/orders", customer, ADDRESS).andExpect(status().isCreated());

		call(HttpMethod.PUT, "/api/admin/products/" + lamp, admin, """
				{"name":"Lampe XL","description":"d","price":500,"imageUrl":"","stockQuantity":4,"active":true}""")
				.andExpect(status().isOk());
		call(HttpMethod.DELETE, "/api/admin/products/" + lamp, admin, null).andExpect(status().isConflict());

		post("/api/orders/my/1/cancel", customer, null).andExpect(status().isOk());
		assertThat(stockOf(lamp)).isEqualTo(5);
		call(HttpMethod.DELETE, "/api/admin/products/" + lamp, admin, null).andExpect(status().isNoContent());

		get("/api/orders/my/1", customer).andExpect(jsonPath("$.items[0].productName").value("Lampe"))
				.andExpect(jsonPath("$.items[0].productId").isEmpty())
				.andExpect(jsonPath("$.totalAmount").value(100.00));
	}

	@Test
	void failedOrderLeavesEverythingUntouched() throws Exception {
		String customer = customerToken("sara@test.ma");
		Long lamp = createProduct("Lampe", "100.00", 5);
		Long tea = createProduct("Théière", "20.00", 5);
		addToCart(customer, lamp, 1);
		addToCart(customer, tea, 5);
		patch("/api/admin/products/" + tea + "/stock", adminToken(), "{\"stockQuantity\":2}")
				.andExpect(status().isOk());

		post("/api/orders", customer, ADDRESS).andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));

		assertThat(stockOf(lamp)).isEqualTo(5);
		get("/api/orders/my", customer).andExpect(jsonPath("$", hasSize(0)));
		get("/api/cart", customer).andExpect(jsonPath("$.items", hasSize(2)));
	}

	@Test
	void simultaneousOrdersNeverOversell() throws Exception {
		Long lamp = createProduct("Lampe", "100.00", 3);
		List<Callable<Integer>> orders = new ArrayList<>();
		for (int i = 0; i < 8; i++) {
			String customer = customerToken("client" + i + "@test.ma");
			addToCart(customer, lamp, 1);
			orders.add(() -> post("/api/orders", customer, ADDRESS).andReturn().getResponse().getStatus());
		}

		assertThat(runTogether(orders)).filteredOn(status -> status == 201).hasSize(3);
		assertThat(stockOf(lamp)).isZero();
	}

	@Test
	void doubleClickCreatesOnlyOneOrder() throws Exception {
		String customer = customerToken("sara@test.ma");
		Long lamp = createProduct("Lampe", "100.00", 10);
		addToCart(customer, lamp, 1);
		Callable<Integer> order = () -> post("/api/orders", customer, ADDRESS).andReturn().getResponse().getStatus();

		assertThat(runTogether(List.of(order, order, order))).containsExactlyInAnyOrder(201, 409, 409);
		assertThat(stockOf(lamp)).isEqualTo(9);
	}

	private static List<Integer> runTogether(List<Callable<Integer>> calls) throws Exception {
		try (var executor = Executors.newFixedThreadPool(calls.size())) {
			List<Integer> statuses = new ArrayList<>();
			for (var future : executor.invokeAll(calls)) {
				statuses.add(future.get());
			}
			return statuses;
		}
	}
}
