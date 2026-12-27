package com.ecommerce.order.entity;

import java.math.BigDecimal;

import com.ecommerce.product.entity.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Ligne de commande figée : modifier le produit plus tard ne change ni le nom ni le prix ici. */
@Entity
@Table(name = "order_items")
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", updatable = false)
	private Order order;

	/** Null si le produit a été supprimé depuis. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", updatable = false)
	private Product product;

	@Column(nullable = false, updatable = false)
	private String productNameSnapshot;

	@Column(nullable = false, updatable = false, precision = 10, scale = 2)
	private BigDecimal unitPriceSnapshot;

	@Column(nullable = false, updatable = false)
	private int quantity;

	@Column(nullable = false, updatable = false, precision = 12, scale = 2)
	private BigDecimal subtotal;

	protected OrderItem() {
	}

	OrderItem(Order order, Product product, int quantity) {
		this.order = order;
		this.product = product;
		this.productNameSnapshot = product.getName();
		this.unitPriceSnapshot = product.getPrice();
		this.quantity = quantity;
		this.subtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
	}

	public Long getId() {
		return id;
	}

	public Product getProduct() {
		return product;
	}

	public String getProductNameSnapshot() {
		return productNameSnapshot;
	}

	public BigDecimal getUnitPriceSnapshot() {
		return unitPriceSnapshot;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}
}
