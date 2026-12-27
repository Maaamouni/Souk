package com.ecommerce.order.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderStatus;

import jakarta.persistence.LockModeType;

public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

	Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

	/** Verrou : deux changements de statut simultanés ne peuvent pas remettre le stock deux fois. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from Order o where o.id = :id")
	Optional<Order> findByIdForUpdate(@Param("id") Long id);

	/** Les filtres null (ou la référence vide) sont ignorés. */
	@EntityGraph(attributePaths = "customer")
	@Query("""
			select o from Order o
			where (:status is null or o.status = :status)
			  and (:customerId is null or o.customer.id = :customerId)
			  and lower(o.reference) like lower(concat('%', :reference, '%'))
			""")
	Page<Order> search(@Param("reference") String reference, @Param("status") OrderStatus status,
			@Param("customerId") Long customerId, Pageable pageable);

	@Query("select o.status as status, count(o) as total from Order o group by o.status")
	List<StatusCount> countByStatus();

	@Query("select coalesce(sum(o.totalAmount), 0) from Order o where o.status = :status")
	BigDecimal sumTotalByStatus(@Param("status") OrderStatus status);

	@Query("select o.createdAt from Order o where o.createdAt >= :since")
	List<LocalDateTime> findCreationDatesSince(@Param("since") LocalDateTime since);

	interface StatusCount {
		OrderStatus getStatus();

		long getTotal();
	}
}
