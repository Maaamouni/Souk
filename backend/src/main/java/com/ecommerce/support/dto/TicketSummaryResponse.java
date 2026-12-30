package com.ecommerce.support.dto;

import java.time.LocalDateTime;

import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;

public record TicketSummaryResponse(Long id, String subject, TicketCategory category, TicketStatus status,
		LocalDateTime createdAt, String customerName) {
}
