package com.ecommerce.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ecommerce.common.exception.ConflictException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, columnDefinition = "text")
	private String description;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	private String imageUrl;

	@Column(nullable = false)
	private int stockQuantity;

	@Column(nullable = false)
	private boolean active;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@Column(nullable = false)
	private LocalDateTime updatedAt = createdAt;

	protected Product() {
	}

	public Product(String name, String description, BigDecimal price, String imageUrl, int stockQuantity,
			boolean active) {
		update(name, description, price, imageUrl, stockQuantity, active);
	}

	public final void update(String name, String description, BigDecimal price, String imageUrl, int stockQuantity,
			boolean active) {
		this.name = name;
		this.description = description;
		this.price = price;
		this.imageUrl = imageUrl;
		this.stockQuantity = stockQuantity;
		this.active = active;
	}

	/** Vérifie que le produit est en vente et que le stock suffit. */
	public void checkAvailable(int quantity) {
		if (!active) {
			throw new ConflictException("PRODUCT_UNAVAILABLE", "« " + name + " » n'est plus en vente.");
		}
		if (quantity > stockQuantity) {
			throw new ConflictException("INSUFFICIENT_STOCK",
					"Stock insuffisant pour « " + name + " » : " + stockQuantity + " disponible(s).");
		}
	}

	public void removeFromStock(int quantity) {
		checkAvailable(quantity);
		stockQuantity -= quantity;
	}

	public void returnToStock(int quantity) {
		stockQuantity += quantity;
	}

	@PreUpdate
	void touch() {
		updatedAt = LocalDateTime.now();
	}

	public void setStockQuantity(int stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public int getStockQuantity() {
		return stockQuantity;
	}

	public boolean isActive() {
		return active;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
}
