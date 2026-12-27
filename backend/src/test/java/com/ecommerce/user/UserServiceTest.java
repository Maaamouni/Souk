package com.ecommerce.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.TestData;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.user.dto.UpdateProfileRequest;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;
	@InjectMocks
	private UserService userService;

	@Test
	void updateProfileChangesOnlyTheName() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(TestData.customer(1)));

		var response = userService.updateProfile(1L, new UpdateProfileRequest(" Lina ", "Idrissi"));

		assertThat(response.firstName()).isEqualTo("Lina");
		assertThat(response.lastName()).isEqualTo("Idrissi");
		assertThat(response.role()).isEqualTo(Role.CUSTOMER);
	}

	@Test
	void customerCanBeDisabled() {
		when(userRepository.findByIdAndRole(1L, Role.CUSTOMER)).thenReturn(Optional.of(TestData.customer(1)));

		assertThat(userService.setCustomerActive(1L, false).active()).isFalse();
	}

	@Test
	void adminAccountIsNotReachableThroughCustomerManagement() {
		when(userRepository.findByIdAndRole(9L, Role.CUSTOMER)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.setCustomerActive(9L, false)).isInstanceOf(NotFoundException.class);
	}
}
