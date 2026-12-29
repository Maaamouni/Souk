package com.ecommerce.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

/** Crée le premier administrateur depuis ADMIN_EMAIL et ADMIN_PASSWORD. Aucun mot de passe par défaut. */
@Component
public class AdminInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
	private static final int MIN_PASSWORD_LENGTH = 12;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AppProperties.Admin admin;

	public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, AppProperties properties) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.admin = properties.admin();
	}

	@Override
	public void run(ApplicationArguments args) {
		if (userRepository.existsByRole(Role.ADMIN)) {
			return;
		}
		if (!StringUtils.hasText(admin.email()) || !StringUtils.hasText(admin.password())) {
			log.warn("Aucun administrateur : définissez ADMIN_EMAIL et ADMIN_PASSWORD puis redémarrez.");
			return;
		}
		if (admin.password().length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalStateException("ADMIN_PASSWORD doit contenir au moins 12 caractères.");
		}
		String email = AuthService.normalizeEmail(admin.email());
		if (userRepository.existsByEmail(email)) {
			throw new IllegalStateException("ADMIN_EMAIL est déjà utilisé par un compte client.");
		}
		userRepository.save(
				new User("Admin", "Boutique", email, passwordEncoder.encode(admin.password()), Role.ADMIN));
		log.info("Compte administrateur créé.");
	}
}
