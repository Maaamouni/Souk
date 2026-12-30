package com.ecommerce.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lit l'en-tête « Authorization: Bearer ... » et authentifie la requête.
 * Le compte est relu en base à chaque appel : une désactivation prend effet immédiatement.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String PREFIX = "Bearer ";

	private final JwtService jwtService;
	private final UserRepository userRepository;

	public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.startsWith(PREFIX)) {
			jwtService.extractUserId(header.substring(PREFIX.length()))
					.flatMap(userRepository::findById)
					.filter(User::isActive)
					.ifPresent(this::authenticate);
		}
		chain.doFilter(request, response);
	}

	private void authenticate(User user) {
		var principal = new AuthenticatedUser(user.getId(), user.getEmail(), user.getRole());
		var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
		SecurityContextHolder.getContext()
				.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities));
	}
}
