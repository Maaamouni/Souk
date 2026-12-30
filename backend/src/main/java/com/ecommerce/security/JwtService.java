package com.ecommerce.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.ecommerce.config.AppProperties;
import com.ecommerce.user.entity.User;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Crée et vérifie les jetons. Le jeton ne porte que l'id : le rôle est toujours relu en base. */
@Service
public class JwtService {

	private static final int MIN_SECRET_BYTES = 32;

	private final SecretKey key;
	private final AppProperties.Jwt properties;

	public JwtService(AppProperties appProperties) {
		this.properties = appProperties.jwt();
		byte[] secret = properties.secret().getBytes(StandardCharsets.UTF_8);
		if (secret.length < MIN_SECRET_BYTES) {
			throw new IllegalStateException("JWT_SECRET doit contenir au moins 32 caractères (voir .env.example).");
		}
		this.key = Keys.hmacShaKeyFor(secret);
	}

	public String generateToken(User user) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(user.getId().toString())
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(properties.expiration())))
				.signWith(key)
				.compact();
	}

	/** Retourne l'id de l'utilisateur, ou vide si le jeton est invalide, falsifié ou expiré. */
	public Optional<Long> extractUserId(String token) {
		try {
			String subject = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
			return Optional.of(Long.valueOf(subject));
		} catch (JwtException | IllegalArgumentException ex) {
			return Optional.empty();
		}
	}

	public long getExpirationSeconds() {
		return properties.expiration().toSeconds();
	}
}
