package com.ecommerce.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.common.response.PageResponse;
import com.ecommerce.user.dto.UpdateProfileRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.mapper.UserMapper;
import com.ecommerce.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public UserResponse getProfile(Long userId) {
		return UserMapper.toResponse(findUser(userId));
	}

	@Transactional
	public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
		User user = findUser(userId);
		user.rename(request.firstName().trim(), request.lastName().trim());
		return UserMapper.toResponse(user);
	}

	public PageResponse<UserResponse> searchCustomers(String search, int page, int size) {
		return PageResponse.of(userRepository.searchCustomers(search.trim(), PageResponse.newestFirst(page, size)),
				UserMapper::toResponse);
	}

	public UserResponse getCustomer(Long customerId) {
		return UserMapper.toResponse(findCustomer(customerId));
	}

	@Transactional
	public UserResponse setCustomerActive(Long customerId, boolean active) {
		User customer = findCustomer(customerId);
		customer.setActive(active);
		return UserMapper.toResponse(customer);
	}

	private User findUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
	}

	/** Un compte administrateur n'est jamais accessible par la gestion des clients. */
	private User findCustomer(Long id) {
		return userRepository.findByIdAndRole(id, Role.CUSTOMER)
				.orElseThrow(() -> new NotFoundException("Client introuvable."));
	}
}
