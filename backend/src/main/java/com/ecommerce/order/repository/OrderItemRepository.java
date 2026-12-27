package com.ecommerce.order.repository;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	boolean existsByProductIdAndOrderStatusIn(Long productId, Collection<OrderStatus> statuses);
}
