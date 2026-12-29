package com.ecommerce.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.auth.dto.AuthResponse;
import com.ecommerce.auth.dto.LoginRequest;
import com.ecommerce.auth.dto.RegisterRequest;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ForbiddenException;
import com.ecommerce.common.exception.UnauthorizedException;
import com.ecommerce.security.JwtService;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.mapper.UserMapper;
import com.ecommerce.user.repository.UserRepository;

@Service
public class AuthService {

	/** BCrypt ne prend pas en compte les octets au-delà du 72e. */
	private static final int BCRYPT_MAX_BYTES = 72;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final String dummyHash;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.dummyHash = passwordEncoder.encode("compte-inexistant");
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (!request.password().equals(request.passwordConfirmation())) {
			throw new BadRequestException("PASSWORD_MISMATCH", "Les deux mots de passe sont différents.");
		}
		if (isTooLong(request.password())) {
			throw new BadRequestException("PASSWORD_TOO_LONG", "Le mot de passe est trop long.");
		}
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmail(email)) {
			throw new ConflictException("EMAIL_ALREADY_USED", "Un compte existe déjà avec cet email.");
		}
		User user = userRepository.save(new User(request.firstName().trim(), request.lastName().trim(), email,
				passwordEncoder.encode(request.password()), Role.CUSTOMER));
		return toAuthResponse(user);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		Optional<User> user = userRepository.findByEmail(normalizeEmail(request.email()));
		// Un hash est toujours comparé : le temps de réponse ne révèle pas si l'email existe.
		String hash = user.map(User::getPasswordHash).orElse(dummyHash);
		boolean passwordMatches = !isTooLong(request.password()) && passwordEncoder.matches(request.password(), hash);
		if (user.isEmpty() || !passwordMatches) {
			throw new UnauthorizedException("BAD_CREDENTIALS", "Email ou mot de passe incorrect.");
		}
		if (!user.get().isActive()) {
			throw new ForbiddenException("ACCOUNT_DISABLED", "Ce compte est désactivé. Contactez la boutique.");
		}
		return toAuthResponse(user.get());
	}

	public static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private static boolean isTooLong(String password) {
		return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
	}

	private AuthResponse toAuthResponse(User user) {
		return new AuthResponse(jwtService.generateToken(user), jwtService.getExpirationSeconds(),
				UserMapper.toResponse(user));
	}
}
