package com.ecommerce.support.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.support.entity.SupportTicket;
import com.ecommerce.support.entity.TicketCategory;
import com.ecommerce.support.entity.TicketStatus;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

	List<SupportTicket> findByCustomerIdOrderByIdDesc(Long customerId);

	Optional<SupportTicket> findByIdAndCustomerId(Long id, Long customerId);

	long countByStatusIn(Collection<TicketStatus> statuses);

	/** Les filtres null sont ignorés. */
	@EntityGraph(attributePaths = "customer")
	@Query("""
			select t from SupportTicket t
			where (:status is null or t.status = :status)
			  and (:category is null or t.category = :category)
			""")
	Page<SupportTicket> search(@Param("status") TicketStatus status, @Param("category") TicketCategory category,
			Pageable pageable);
}
