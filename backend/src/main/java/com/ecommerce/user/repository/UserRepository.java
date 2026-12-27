package com.ecommerce.user.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByEmail(String email);

	boolean existsByRole(Role role);

	long countByRole(Role role);

	Optional<User> findByEmail(String email);

	Optional<User> findByIdAndRole(Long id, Role role);

	/** Une recherche vide retourne tous les clients. */
	@Query("""
			select u from User u
			where u.role = com.ecommerce.user.entity.Role.CUSTOMER
			  and (lower(concat(u.firstName, ' ', u.lastName)) like lower(concat('%', :search, '%'))
			       or lower(u.email) like lower(concat('%', :search, '%')))
			""")
	Page<User> searchCustomers(@Param("search") String search, Pageable pageable);
}
