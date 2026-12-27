package com.ecommerce.product.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;

/** Catalogue public : uniquement les produits actifs. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	List<ProductResponse> list() {
		return productService.getActiveProducts();
	}

	@GetMapping("/{id}")
	ProductResponse get(@PathVariable Long id) {
		return productService.getActiveProduct(id);
	}
}
