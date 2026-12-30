package com.ecommerce.support.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.common.response.PageResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.support.dto.CreateTicketRequest;
import com.ecommerce.support.dto.TicketResponse;
import com.ecommerce.support.dto.TicketSummaryResponse;
import com.ecommerce.support.entity.SupportTicket;
import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;
import com.ecommerce.support.mapper.SupportMapper;
import com.ecommerce.support.repository.SupportTicketRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class SupportService {

	private final SupportTicketRepository ticketRepository;
	private final OrderRepository orderRepository;
	private final UserRepository userRepository;

	public SupportService(SupportTicketRepository ticketRepository, OrderRepository orderRepository,
			UserRepository userRepository) {
		this.ticketRepository = ticketRepository;
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public TicketResponse create(Long customerId, CreateTicketRequest request) {
		Order order = request.orderId() == null ? null : findOwnedOrder(customerId, request.orderId());
		SupportTicket ticket = new SupportTicket(findUser(customerId), order, request.subject().trim(),
				request.category(), request.message().trim());
		return SupportMapper.toResponse(ticketRepository.save(ticket));
	}

	public List<TicketSummaryResponse> getCustomerTickets(Long customerId) {
		return ticketRepository.findByCustomerIdOrderByIdDesc(customerId).stream().map(SupportMapper::toSummary)
				.toList();
	}

	public TicketResponse getCustomerTicket(Long customerId, Long ticketId) {
		return SupportMapper.toResponse(findOwnedTicket(customerId, ticketId));
	}

	@Transactional
	public TicketResponse replyAsCustomer(Long customerId, Long ticketId, String message) {
		SupportTicket ticket = findOwnedTicket(customerId, ticketId);
		ticket.addReply(ticket.getCustomer(), message.trim());
		return SupportMapper.toResponse(ticket);
	}

	public PageResponse<TicketSummaryResponse> search(TicketStatus status, TicketCategory category, int page,
			int size) {
		return PageResponse.of(ticketRepository.search(status, category, PageResponse.newestFirst(page, size)),
				SupportMapper::toSummary);
	}

	public TicketResponse getTicket(Long ticketId) {
		return SupportMapper.toResponse(findTicket(ticketId));
	}

	@Transactional
	public TicketResponse replyAsAdmin(Long adminId, Long ticketId, String message) {
		SupportTicket ticket = findTicket(ticketId);
		ticket.addReply(findUser(adminId), message.trim());
		return SupportMapper.toResponse(ticket);
	}

	@Transactional
	public TicketResponse updateStatus(Long ticketId, TicketStatus status) {
		SupportTicket ticket = findTicket(ticketId);
		ticket.changeStatus(status);
		return SupportMapper.toResponse(ticket);
	}

	private SupportTicket findTicket(Long id) {
		return ticketRepository.findById(id).orElseThrow(SupportService::ticketNotFound);
	}

	private SupportTicket findOwnedTicket(Long customerId, Long ticketId) {
		return ticketRepository.findByIdAndCustomerId(ticketId, customerId).orElseThrow(SupportService::ticketNotFound);
	}

	private Order findOwnedOrder(Long customerId, Long orderId) {
		return orderRepository.findByIdAndCustomerId(orderId, customerId)
				.orElseThrow(() -> new NotFoundException("Commande introuvable."));
	}

	private User findUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
	}

	private static NotFoundException ticketNotFound() {
		return new NotFoundException("Demande introuvable.");
	}
}
