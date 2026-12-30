package com.ecommerce.support.controller;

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

import com.ecommerce.security.AuthenticatedUser;
import com.ecommerce.support.dto.CreateTicketRequest;
import com.ecommerce.support.dto.ReplyRequest;
import com.ecommerce.support.dto.TicketResponse;
import com.ecommerce.support.dto.TicketSummaryResponse;
import com.ecommerce.support.service.SupportService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/support/tickets")
public class SupportController {

	private final SupportService supportService;

	public SupportController(SupportService supportService) {
		this.supportService = supportService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	TicketResponse create(@AuthenticationPrincipal AuthenticatedUser user,
			@Valid @RequestBody CreateTicketRequest request) {
		return supportService.create(user.id(), request);
	}

	@GetMapping("/my")
	List<TicketSummaryResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
		return supportService.getCustomerTickets(user.id());
	}

	@GetMapping("/my/{id}")
	TicketResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
		return supportService.getCustomerTicket(user.id(), id);
	}

	@PostMapping("/my/{id}/replies")
	TicketResponse reply(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
			@Valid @RequestBody ReplyRequest request) {
		return supportService.replyAsCustomer(user.id(), id, request.message());
	}
}
