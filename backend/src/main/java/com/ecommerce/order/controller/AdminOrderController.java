package com.ecommerce.order.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.common.response.PageResponse;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.OrderSummaryResponse;
import com.ecommerce.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.security.AuthenticatedUser;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

	private final OrderService orderService;

	public AdminOrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping
	PageResponse<OrderSummaryResponse> search(@RequestParam(defaultValue = "") String reference,
			@RequestParam(required = false) OrderStatus status, @RequestParam(required = false) Long customerId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return orderService.search(reference, status, customerId, page, size);
	}

	@GetMapping("/{id}")
	OrderResponse get(@PathVariable Long id) {
		return orderService.getOrder(id);
	}

	@PatchMapping("/{id}/status")
	OrderResponse updateStatus(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id,
			@Valid @RequestBody UpdateOrderStatusRequest request) {
		return orderService.updateStatus(admin.id(), id, request.status());
	}
}
