package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;

public final class ProductMapper {

	private ProductMapper() {
	}

	public static Product toEntity(ProductRequest request) {
		return new Product(request.name().trim(), request.description().trim(), request.price(), request.imageUrl(),
				request.stockQuantity(), request.active());
	}

	public static void updateEntity(Product product, ProductRequest request) {
		product.update(request.name().trim(), request.description().trim(), request.price(), request.imageUrl(),
				request.stockQuantity(), request.active());
	}

	public static ProductResponse toResponse(Product product) {
		return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getPrice(),
				product.getImageUrl(), product.getStockQuantity(), product.isActive(), product.getCreatedAt(),
				product.getUpdatedAt());
	}
}
