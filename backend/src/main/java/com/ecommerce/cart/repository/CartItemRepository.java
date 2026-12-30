package com.ecommerce.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.cart.entity.CartItem;

import jakarta.persistence.LockModeType;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

	@EntityGraph(attributePaths = "product")
	List<CartItem> findByUserIdOrderByIdAsc(Long userId);

	Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

	Optional<CartItem> findByIdAndUserId(Long id, Long userId);

	/** Verrou du panier : un double clic sur « Commander » ne crée pas deux commandes. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from CartItem c where c.user.id = :userId order by c.id")
	List<CartItem> findByUserIdForUpdate(@Param("userId") Long userId);
}
