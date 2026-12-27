package com.ecommerce.product.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.product.entity.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findAllByOrderByIdAsc();

	List<Product> findByActiveTrueOrderByIdAsc();

	Optional<Product> findByIdAndActiveTrue(Long id);

	List<Product> findByStockQuantityLessThanEqualOrderByStockQuantityAscIdAsc(int threshold);

	/** Verrouille les lignes jusqu'à la fin de la transaction, toujours dans le même ordre (pas d'interblocage). */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Product p where p.id in :ids order by p.id")
	List<Product> findAllForUpdate(@Param("ids") Collection<Long> ids);

	/** Met en file les créations de produits : deux ajouts simultanés ne peuvent pas dépasser la limite. */
	@Query(value = "select cast(pg_advisory_xact_lock(6) as text)", nativeQuery = true)
	String lockProductCreation();
}
