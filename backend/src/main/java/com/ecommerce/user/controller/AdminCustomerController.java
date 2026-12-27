package com.ecommerce.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.common.dto.ActiveRequest;
import com.ecommerce.common.response.PageResponse;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

	private final UserService userService;

	public AdminCustomerController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	PageResponse<UserResponse> search(@RequestParam(defaultValue = "") String search,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return userService.searchCustomers(search, page, size);
	}

	@GetMapping("/{id}")
	UserResponse get(@PathVariable Long id) {
		return userService.getCustomer(id);
	}

	@PatchMapping("/{id}/active")
	UserResponse setActive(@PathVariable Long id, @Valid @RequestBody ActiveRequest request) {
		return userService.setCustomerActive(id, request.active());
	}
}
