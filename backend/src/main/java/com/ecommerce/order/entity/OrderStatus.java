package com.ecommerce.order.entity;

import java.util.Set;

/** Cycle de vie d'une commande. Les seules transitions permises sont celles listées ici. */
public enum OrderStatus {
	PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

	/** Commandes ni livrées ni annulées. */
	public static final Set<OrderStatus> IN_PROGRESS_STATUSES = Set.of(PENDING, CONFIRMED, PROCESSING, SHIPPED);

	public Set<OrderStatus> nextStatuses() {
		return switch (this) {
			case PENDING -> Set.of(CONFIRMED, CANCELLED);
			case CONFIRMED -> Set.of(PROCESSING, CANCELLED);
			case PROCESSING -> Set.of(SHIPPED, CANCELLED);
			case SHIPPED -> Set.of(DELIVERED);
			case DELIVERED, CANCELLED -> Set.of();
		};
	}

	public boolean canChangeTo(OrderStatus next) {
		return nextStatuses().contains(next);
	}
}
