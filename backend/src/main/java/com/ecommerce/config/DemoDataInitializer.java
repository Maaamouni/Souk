package com.ecommerce.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;

/** Remplit un catalogue vide avec des produits d'exemple, seulement si DEMO_DATA=true. */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

	private final ProductRepository productRepository;

	public DemoDataInitializer(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (productRepository.count() > 0) {
			return;
		}
		productRepository.saveAll(List.of(
				product("Théière en laiton", "Théière martelée, contenance 80 cl. Se lave à la main.", "349.00",
						"theiere", 18),
				product("Tajine émaillé", "Tajine en terre cuite émaillée, diamètre 28 cm. Pour 4 personnes.", "279.00",
						"tajine", 12),
				product("Lanterne ajourée", "Lanterne en métal découpé, hauteur 35 cm. Bougie non fournie.", "420.00",
						"lanterne", 4),
				product("Pouf en cuir", "Pouf en cuir cousu main, diamètre 50 cm. Livré non garni.", "690.00", "pouf",
						9),
				product("Tapis en laine", "Tapis en laine nouée à la main, 120 × 180 cm.", "1850.00", "tapis", 3),
				product("Verres à thé, lot de 6", "Six verres décorés, contenance 15 cl chacun.", "180.00", "verres",
						25)));
	}

	private static Product product(String name, String description, String price, String image, int stock) {
		return new Product(name, description, new BigDecimal(price), "/images/products/" + image + ".svg", stock, true);
	}
}
