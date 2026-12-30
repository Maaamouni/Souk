package com.ecommerce.support.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.order.entity.Order;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "support_tickets")
public class SupportTicket {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", updatable = false)
	private User customer;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", updatable = false)
	private Order order;

	@Column(nullable = false, updatable = false)
	private String subject;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private TicketCategory category;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TicketStatus status = TicketStatus.OPEN;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<SupportReply> replies = new ArrayList<>();

	protected SupportTicket() {
	}

	public SupportTicket(User customer, Order order, String subject, TicketCategory category, String message) {
		this.customer = customer;
		this.order = order;
		this.subject = subject;
		this.category = category;
		this.message = message;
	}

	/**
	 * Une réponse de la boutique passe le ticket en attente du client ;
	 * une réponse du client le remet entre les mains de la boutique.
	 */
	public void addReply(User author, String text) {
		checkNotClosed();
		replies.add(new SupportReply(this, author, text));
		if (author.getRole() == Role.ADMIN) {
			status = TicketStatus.WAITING_FOR_CUSTOMER;
		} else if (status != TicketStatus.OPEN) {
			status = TicketStatus.IN_PROGRESS;
		}
	}

	public void changeStatus(TicketStatus newStatus) {
		checkNotClosed();
		status = newStatus;
	}

	private void checkNotClosed() {
		if (status == TicketStatus.CLOSED) {
			throw new ConflictException("TICKET_CLOSED", "Cette demande est fermée.");
		}
	}

	public Long getId() {
		return id;
	}

	public User getCustomer() {
		return customer;
	}

	public Order getOrder() {
		return order;
	}

	public String getSubject() {
		return subject;
	}

	public TicketCategory getCategory() {
		return category;
	}

	public String getMessage() {
		return message;
	}

	public TicketStatus getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public List<SupportReply> getReplies() {
		return replies;
	}
}
