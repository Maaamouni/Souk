package com.ecommerce.support.mapper;

import com.ecommerce.order.entity.Order;
import com.ecommerce.support.dto.ReplyResponse;
import com.ecommerce.support.dto.TicketResponse;
import com.ecommerce.support.dto.TicketSummaryResponse;
import com.ecommerce.support.entity.SupportReply;
import com.ecommerce.support.entity.SupportTicket;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;

public final class SupportMapper {

	private SupportMapper() {
	}

	public static TicketSummaryResponse toSummary(SupportTicket ticket) {
		return new TicketSummaryResponse(ticket.getId(), ticket.getSubject(), ticket.getCategory(), ticket.getStatus(),
				ticket.getCreatedAt(), ticket.getCustomer().getFullName());
	}

	public static TicketResponse toResponse(SupportTicket ticket) {
		User customer = ticket.getCustomer();
		Order order = ticket.getOrder();
		return new TicketResponse(ticket.getId(), ticket.getSubject(), ticket.getCategory(), ticket.getStatus(),
				ticket.getMessage(), ticket.getCreatedAt(), customer.getId(), customer.getFullName(),
				customer.getEmail(), order == null ? null : order.getId(), order == null ? null : order.getReference(),
				ticket.getReplies().stream().map(SupportMapper::toReply).toList());
	}

	private static ReplyResponse toReply(SupportReply reply) {
		return new ReplyResponse(reply.getAuthor().getFullName(), reply.getAuthor().getRole() == Role.ADMIN,
				reply.getMessage(), reply.getCreatedAt());
	}
}
