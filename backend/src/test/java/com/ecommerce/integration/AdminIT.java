package com.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

class AdminIT extends IntegrationTest {

	private static final String PRODUCT = """
			{"name":"Produit","description":"d","price":10.50,"imageUrl":"/images/p.svg","stockQuantity":3,"active":false}""";

	@Test
	void sixProductsMaximumEvenWithSimultaneousCreations() throws Exception {
		String admin = adminToken();
		List<Callable<Integer>> creations = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			creations.add(() -> post("/api/admin/products", admin, PRODUCT).andReturn().getResponse().getStatus());
		}
		try (var executor = Executors.newFixedThreadPool(creations.size())) {
			executor.invokeAll(creations);
		}

		assertThat(productRepository.count()).isEqualTo(6);
		post("/api/admin/products", admin, PRODUCT).andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("PRODUCT_LIMIT_REACHED"));
		get("/api/products", null).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void invalidProductIsRejected() throws Exception {
		post("/api/admin/products", adminToken(), """
				{"name":"P","description":"d","price":-1,"imageUrl":"javascript:alert(1)","stockQuantity":-2,"active":true}""")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.price").exists())
				.andExpect(jsonPath("$.fieldErrors.imageUrl").exists())
				.andExpect(jsonPath("$.fieldErrors.stockQuantity").exists());
	}

	@Test
	void ordersCanBeSearchedAndStatusRulesApply() throws Exception {
		String customer = customerToken("sara@test.ma");
		String admin = adminToken();
		Long product = createProduct("Lampe", "100.00", 5);
		for (int i = 0; i < 2; i++) {
			addToCart(customer, product, 1);
			post("/api/orders", customer, ADDRESS).andExpect(status().isCreated());
		}
		String reference = jdbc.queryForObject("select reference from orders where id = 1", String.class);

		get("/api/admin/orders?reference=" + reference.toLowerCase(), admin)
				.andExpect(jsonPath("$.totalElements").value(1));
		get("/api/admin/orders?size=1", admin).andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.totalPages").value(2));
		patch("/api/admin/orders/1/status", admin, "{\"status\":\"DELIVERED\"}").andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
		patch("/api/admin/orders/1/status", admin, "{\"status\":\"CONFIRMED\"}").andExpect(status().isOk());
		get("/api/admin/orders?status=CONFIRMED", admin).andExpect(jsonPath("$.totalElements").value(1));
		get("/api/admin/orders?status=INCONNU", admin).andExpect(status().isBadRequest());
		get("/api/admin/orders?customerId=1", admin).andExpect(jsonPath("$.totalElements").value(2));
	}

	@Test
	void customersCanBeSearchedWithoutExposingPasswords() throws Exception {
		customerToken("sara@test.ma");
		customerToken("omar@test.ma");
		String admin = adminToken();

		get("/api/admin/customers", admin).andExpect(jsonPath("$.totalElements").value(2));
		get("/api/admin/customers?search=OMAR", admin).andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].passwordHash").doesNotExist());
	}

	@Test
	void supportConversation() throws Exception {
		String customer = customerToken("sara@test.ma");
		String admin = adminToken();
		addToCart(customer, createProduct("Lampe", "100.00", 5), 1);
		post("/api/orders", customer, ADDRESS);
		post("/api/support/tickets", customer,
				"{\"subject\":\"Retard\",\"category\":\"DELIVERY\",\"message\":\"Bonjour\",\"orderId\":1}")
				.andExpect(status().isCreated()).andExpect(jsonPath("$.orderReference").exists());

		get("/api/admin/support/tickets?category=DELIVERY&status=OPEN", admin)
				.andExpect(jsonPath("$.totalElements").value(1));
		post("/api/admin/support/tickets/1/replies", admin, "{\"message\":\"Demain\"}").andExpect(status().isOk());
		get("/api/support/tickets/my/1", customer).andExpect(jsonPath("$.status").value("WAITING_FOR_CUSTOMER"))
				.andExpect(jsonPath("$.replies[0].fromSupport").value(true));

		patch("/api/admin/support/tickets/1/status", admin, "{\"status\":\"CLOSED\"}").andExpect(status().isOk());
		post("/api/support/tickets/my/1/replies", customer, "{\"message\":\"Merci\"}").andExpect(status().isConflict());
	}
}
