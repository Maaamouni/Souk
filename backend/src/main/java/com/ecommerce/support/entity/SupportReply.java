package com.ecommerce.support.entity;

import java.time.LocalDateTime;

import com.ecommerce.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "support_replies")
public class SupportReply {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ticket_id", updatable = false)
	private SupportTicket ticket;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", updatable = false)
	private User author;

	@Column(nullable = false, updatable = false, columnDefinition = "text")
	private String message;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	protected SupportReply() {
	}

	SupportReply(SupportTicket ticket, User author, String message) {
		this.ticket = ticket;
		this.author = author;
		this.message = message;
	}

	public User getAuthor() {
		return author;
	}

	public String getMessage() {
		return message;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
