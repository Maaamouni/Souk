package com.ecommerce.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.security.JwtService;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

/**
 * Base des tests d'intégration : application complète (HTTP, sécurité, services, SQL)
 * sur un vrai PostgreSQL lancé dans Docker. La base est vidée avant chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class IntegrationTest {

	protected static final String ADDRESS = """
			{"shippingAddress":"12 rue des Orangers","shippingCity":"Rabat","shippingPostalCode":"10000","shippingCountry":"Maroc"}""";

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private JwtService jwtService;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	protected JdbcTemplate jdbc;
	@Autowired
	protected UserRepository userRepository;
	@Autowired
	protected ProductRepository productRepository;

	@TestConfiguration(proxyBeanMethods = false)
	static class DatabaseConfiguration {

		@Bean
		@ServiceConnection
		PostgreSQLContainer postgres() {
			return new PostgreSQLContainer("postgres:17-alpine");
		}
	}

	@BeforeEach
	void cleanDatabase() {
		jdbc.execute("truncate users, products restart identity cascade");
	}

	protected String customerToken(String email) {
		return token(email, Role.CUSTOMER);
	}

	protected String adminToken() {
		return token("admin@test.ma", Role.ADMIN);
	}

	private String token(String email, Role role) {
		return jwtService.generateToken(
				userRepository.save(new User("Sara", "Alami", email, passwordEncoder.encode("motdepasse1"), role)));
	}

	protected Long createProduct(String name, String price, int stock) {
		return productRepository.save(new Product(name, "Description", new BigDecimal(price), null, stock, true))
				.getId();
	}

	protected int stockOf(Long productId) {
		return productRepository.findById(productId).orElseThrow().getStockQuantity();
	}

	/** Envoie une requête JSON ; {@code token} et {@code body} peuvent être null. */
	protected ResultActions call(HttpMethod method, String url, String token, String body) throws Exception {
		var builder = request(method, url);
		if (token != null) {
			builder.header("Authorization", "Bearer " + token);
		}
		if (body != null) {
			builder.contentType(MediaType.APPLICATION_JSON).content(body);
		}
		return mockMvc.perform(builder);
	}

	protected ResultActions get(String url, String token) throws Exception {
		return call(HttpMethod.GET, url, token, null);
	}

	protected ResultActions post(String url, String token, String body) throws Exception {
		return call(HttpMethod.POST, url, token, body);
	}

	protected ResultActions patch(String url, String token, String body) throws Exception {
		return call(HttpMethod.PATCH, url, token, body);
	}

	protected void addToCart(String token, Long productId, int quantity) throws Exception {
		post("/api/cart/items", token, "{\"productId\":%d,\"quantity\":%d}".formatted(productId, quantity));
	}
}
