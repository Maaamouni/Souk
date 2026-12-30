package com.ecommerce.integration;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SecurityIT extends IntegrationTest {

	@ParameterizedTest
	@ValueSource(strings = { "/api/admin/dashboard/summary", "/api/admin/products", "/api/admin/orders",
			"/api/admin/customers", "/api/admin/support/tickets" })
	void adminEndpointsAreReservedToAdmins(String url) throws Exception {
		get(url, null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		get(url, customerToken("sara@test.ma")).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		get(url, adminToken()).andExpect(status().isOk());
	}

	@Test
	void catalogIsPublicButCartIsNot() throws Exception {
		get("/api/products", null).andExpect(status().isOk());
		get("/api/cart", null).andExpect(status().isUnauthorized());
		get("/api/cart", "jeton.invalide").andExpect(status().isUnauthorized());
	}

	@Test
	void disablingAnAccountCutsItsAccessImmediately() throws Exception {
		String customer = customerToken("sara@test.ma");
		Long id = userRepository.findByEmail("sara@test.ma").orElseThrow().getId();
		get("/api/cart", customer).andExpect(status().isOk());

		patch("/api/admin/customers/" + id + "/active", adminToken(), "{\"active\":false}").andExpect(status().isOk());

		get("/api/cart", customer).andExpect(status().isUnauthorized());
		post("/api/auth/login", null, "{\"email\":\"sara@test.ma\",\"password\":\"motdepasse1\"}")
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCOUNT_DISABLED"));
	}

	@Test
	void customerSeesOnlyTheirOwnOrdersAndTickets() throws Exception {
		String owner = customerToken("sara@test.ma");
		String other = customerToken("omar@test.ma");
		addToCart(owner, createProduct("Lampe", "100.00", 5), 1);
		post("/api/orders", owner, ADDRESS).andExpect(status().isCreated());
		post("/api/support/tickets", owner, "{\"subject\":\"Aide\",\"category\":\"OTHER\",\"message\":\"Bonjour\"}")
				.andExpect(status().isCreated());

		get("/api/orders/my/1", owner).andExpect(status().isOk());
		get("/api/orders/my/1", other).andExpect(status().isNotFound());
		post("/api/orders/my/1/cancel", other, null).andExpect(status().isNotFound());
		get("/api/support/tickets/my/1", other).andExpect(status().isNotFound());
		post("/api/support/tickets/my/1/replies", other, "{\"message\":\"x\"}").andExpect(status().isNotFound());
	}
}
