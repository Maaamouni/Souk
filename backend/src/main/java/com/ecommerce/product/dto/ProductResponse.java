package com.ecommerce.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(Long id, String name, String description, BigDecimal price, String imageUrl,
		int stockQuantity, boolean active, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
