package com.ecommerce.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.ecommerce.TestData;
import com.ecommerce.config.AppProperties;

class JwtServiceTest {

	private static final String SECRET = "un-secret-de-test-assez-long-0123456789";

	@Test
	void tokenRoundTripReturnsUserId() {
		JwtService service = service(SECRET, Duration.ofHours(1));

		assertThat(service.extractUserId(service.generateToken(TestData.customer(42)))).contains(42L);
	}

	@Test
	void expiredForgedOrMalformedTokensAreRejected() {
		JwtService service = service(SECRET, Duration.ofHours(1));
		String expired = service(SECRET, Duration.ofMinutes(-1)).generateToken(TestData.customer(1));
		String forged = service("un-autre-secret-tout-aussi-long-987654", Duration.ofHours(1))
				.generateToken(TestData.customer(1));

		assertThat(service.extractUserId(expired)).isEmpty();
		assertThat(service.extractUserId(forged)).isEmpty();
		assertThat(service.extractUserId("nimporte.quoi")).isEmpty();
		assertThat(service.extractUserId("")).isEmpty();
	}

	@Test
	void shortSecretPreventsStartup() {
		assertThatThrownBy(() -> service("trop-court", Duration.ofHours(1))).isInstanceOf(IllegalStateException.class);
	}

	private static JwtService service(String secret, Duration expiration) {
		return new JwtService(new AppProperties(new AppProperties.Jwt(secret, expiration), null, null, 5, false));
	}
}
