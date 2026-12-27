package com.ecommerce.order.entity;

import java.time.LocalDateTime;

import com.ecommerce.user.entity.User;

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
import jakarta.persistence.Table;

@Entity
@Table(name = "order_status_history")
public class OrderStatusHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", updatable = false)
	private Order order;

	/** Null pour la création de la commande. */
	@Enumerated(EnumType.STRING)
	@Column(updatable = false)
	private OrderStatus previousStatus;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private OrderStatus newStatus;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "changed_by", updatable = false)
	private User changedBy;

	@Column(nullable = false, updatable = false)
	private LocalDateTime changedAt = LocalDateTime.now();

	protected OrderStatusHistory() {
	}

	OrderStatusHistory(Order order, OrderStatus previousStatus, OrderStatus newStatus, User changedBy) {
		this.order = order;
		this.previousStatus = previousStatus;
		this.newStatus = newStatus;
		this.changedBy = changedBy;
	}

	public OrderStatus getPreviousStatus() {
		return previousStatus;
	}

	public OrderStatus getNewStatus() {
		return newStatus;
	}

	public User getChangedBy() {
		return changedBy;
	}

	public LocalDateTime getChangedAt() {
		return changedAt;
	}
}
