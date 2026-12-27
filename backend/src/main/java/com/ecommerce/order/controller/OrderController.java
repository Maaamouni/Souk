package com.ecommerce.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.OrderSummaryResponse;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.security.AuthenticatedUser;

import jakarta.validation.Valid;

/** Commandes du client connecté. Son id vient du jeton, jamais de la requête. */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	OrderResponse create(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody CreateOrderRequest request) {
		return orderService.createFromCart(user.id(), request);
	}

	@GetMapping("/my")
	List<OrderSummaryResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
		return orderService.getCustomerOrders(user.id());
	}

	@GetMapping("/my/{id}")
	OrderResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
		return orderService.getCustomerOrder(user.id(), id);
	}

	@PostMapping("/my/{id}/cancel")
	OrderResponse cancel(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
		return orderService.cancelByCustomer(user.id(), id);
	}
}
