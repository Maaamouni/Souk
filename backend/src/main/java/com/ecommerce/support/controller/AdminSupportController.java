package com.ecommerce.support.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.common.response.PageResponse;
import com.ecommerce.security.AuthenticatedUser;
import com.ecommerce.support.dto.ReplyRequest;
import com.ecommerce.support.dto.TicketResponse;
import com.ecommerce.support.dto.TicketSummaryResponse;
import com.ecommerce.support.dto.UpdateTicketStatusRequest;
import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;
import com.ecommerce.support.service.SupportService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/support/tickets")
public class AdminSupportController {

	private final SupportService supportService;

	public AdminSupportController(SupportService supportService) {
		this.supportService = supportService;
	}

	@GetMapping
	PageResponse<TicketSummaryResponse> search(@RequestParam(required = false) TicketStatus status,
			@RequestParam(required = false) TicketCategory category, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return supportService.search(status, category, page, size);
	}

	@GetMapping("/{id}")
	TicketResponse get(@PathVariable Long id) {
		return supportService.getTicket(id);
	}

	@PostMapping("/{id}/replies")
	TicketResponse reply(@AuthenticationPrincipal AuthenticatedUser admin, @PathVariable Long id,
			@Valid @RequestBody ReplyRequest request) {
		return supportService.replyAsAdmin(admin.id(), id, request.message());
	}

	@PatchMapping("/{id}/status")
	TicketResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateTicketStatusRequest request) {
		return supportService.updateStatus(id, request.status());
	}
}
