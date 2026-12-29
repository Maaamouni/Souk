package com.ecommerce.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.auth.dto.LoginRequest;
import com.ecommerce.auth.dto.RegisterRequest;
import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ForbiddenException;
import com.ecommerce.common.exception.UnauthorizedException;
import com.ecommerce.security.JwtService;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	private static final String PASSWORD = "motdepasse1";

	@Mock
	private UserRepository userRepository;
	@Mock
	private JwtService jwtService;

	private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
	private AuthService authService;

	@BeforeEach
	void setUp() {
		authService = new AuthService(userRepository, encoder, jwtService);
		lenient().when(jwtService.generateToken(any())).thenReturn("jeton");
	}

	@Test
	void registerCreatesCustomerWithHashedPasswordAndNormalizedEmail() {
		when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));

		var response = authService.register(request("  Sara@Test.MA ", PASSWORD, PASSWORD));

		ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(saved.capture());
		assertThat(saved.getValue().getEmail()).isEqualTo("sara@test.ma");
		assertThat(saved.getValue().getRole()).isEqualTo(Role.CUSTOMER);
		assertThat(encoder.matches(PASSWORD, saved.getValue().getPasswordHash())).isTrue();
		assertThat(response.token()).isEqualTo("jeton");
	}

	@Test
	void registerRejectsDuplicateEmail() {
		when(userRepository.existsByEmail("sara@test.ma")).thenReturn(true);

		assertThatThrownBy(() -> authService.register(request("sara@test.ma", PASSWORD, PASSWORD)))
				.isInstanceOf(ConflictException.class);
		verify(userRepository, never()).save(any());
	}

	@Test
	void registerRejectsDifferentPasswords() {
		assertThatThrownBy(() -> authService.register(request("sara@test.ma", PASSWORD, "autrechose")))
				.isInstanceOf(BadRequestException.class);
	}

	@Test
	void registerRejectsPasswordBeyondBcryptLimit() {
		String tooLong = "é".repeat(40); // 40 caractères mais 80 octets

		assertThatThrownBy(() -> authService.register(request("sara@test.ma", tooLong, tooLong)))
				.isInstanceOf(BadRequestException.class);
	}

	@Test
	void loginReturnsToken() {
		when(userRepository.findByEmail("sara@test.ma")).thenReturn(Optional.of(user(true)));

		assertThat(authService.login(new LoginRequest("SARA@test.ma", PASSWORD)).token()).isEqualTo("jeton");
	}

	@Test
	void loginGivesSameErrorForUnknownEmailAndWrongPassword() {
		when(userRepository.findByEmail("inconnu@test.ma")).thenReturn(Optional.empty());
		when(userRepository.findByEmail("sara@test.ma")).thenReturn(Optional.of(user(true)));

		assertThatThrownBy(() -> authService.login(new LoginRequest("inconnu@test.ma", PASSWORD)))
				.isInstanceOf(UnauthorizedException.class).hasMessage("Email ou mot de passe incorrect.");
		assertThatThrownBy(() -> authService.login(new LoginRequest("sara@test.ma", "mauvais-mdp")))
				.isInstanceOf(UnauthorizedException.class).hasMessage("Email ou mot de passe incorrect.");
	}

	@Test
	void loginRejectsDisabledAccount() {
		when(userRepository.findByEmail("sara@test.ma")).thenReturn(Optional.of(user(false)));

		assertThatThrownBy(() -> authService.login(new LoginRequest("sara@test.ma", PASSWORD)))
				.isInstanceOf(ForbiddenException.class);
	}

	private User user(boolean active) {
		User user = new User("Sara", "Alami", "sara@test.ma", encoder.encode(PASSWORD), Role.CUSTOMER);
		user.setActive(active);
		return user;
	}

	private static RegisterRequest request(String email, String password, String confirmation) {
		return new RegisterRequest("Sara", "Alami", email, password, confirmation);
	}
}
