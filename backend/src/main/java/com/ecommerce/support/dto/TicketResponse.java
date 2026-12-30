package com.ecommerce.support.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;

public record TicketResponse(Long id, String subject, TicketCategory category, TicketStatus status, String message,
		LocalDateTime createdAt, Long customerId, String customerName, String customerEmail, Long orderId,
		String orderReference, List<ReplyResponse> replies) {
}
