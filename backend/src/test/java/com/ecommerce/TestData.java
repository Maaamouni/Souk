package com.ecommerce;

import java.math.BigDecimal;

import org.springframework.test.util.ReflectionTestUtils;

import com.ecommerce.product.entity.Product;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;

/** Entités prêtes à l'emploi pour les tests unitaires, avec un id comme si elles venaient de la base. */
public final class TestData {

	private TestData() {
	}

	public static User customer(long id) {
		return withId(new User("Sara", "Alami", "sara" + id + "@test.ma", "hash", Role.CUSTOMER), id);
	}

	public static User admin(long id) {
		return withId(new User("Admin", "Boutique", "admin@test.ma", "hash", Role.ADMIN), id);
	}

	public static Product product(long id, String price, int stock) {
		return withId(new Product("Produit " + id, "Description", new BigDecimal(price), null, stock, true), id);
	}

	public static <T> T withId(T entity, long id) {
		ReflectionTestUtils.setField(entity, "id", id);
		return entity;
	}
}
