package com.ecommerce.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration propre à l'application (préfixe {@code app} dans application.yml). */
@ConfigurationProperties("app")
public record AppProperties(Jwt jwt, Cors cors, Admin admin, int lowStockThreshold, boolean demoData) {

	public record Jwt(String secret, Duration expiration) {
	}

	public record Cors(List<String> allowedOrigins) {
	}

	public record Admin(String email, String password) {
	}
}
