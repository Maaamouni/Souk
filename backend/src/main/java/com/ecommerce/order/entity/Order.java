package com.ecommerce.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.product.entity.Product;
import com.ecommerce.user.entity.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, updatable = false)
	private String reference;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", updatable = false)
	private User customer;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus status = OrderStatus.PENDING;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAmount = BigDecimal.ZERO;

	@Column(nullable = false)
	private String shippingAddress;

	@Column(nullable = false)
	private String shippingCity;

	@Column(nullable = false)
	private String shippingPostalCode;

	@Column(nullable = false)
	private String shippingCountry;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<OrderItem> items = new ArrayList<>();

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<OrderStatusHistory> history = new ArrayList<>();

	protected Order() {
	}

	public Order(String reference, User customer, String shippingAddress, String shippingCity,
			String shippingPostalCode, String shippingCountry) {
		this.reference = reference;
		this.customer = customer;
		this.shippingAddress = shippingAddress;
		this.shippingCity = shippingCity;
		this.shippingPostalCode = shippingPostalCode;
		this.shippingCountry = shippingCountry;
		this.history.add(new OrderStatusHistory(this, null, OrderStatus.PENDING, customer));
	}

	/** Copie le nom et le prix actuels du produit, puis met à jour le total. */
	public void addItem(Product product, int quantity) {
		OrderItem item = new OrderItem(this, product, quantity);
		items.add(item);
		totalAmount = totalAmount.add(item.getSubtotal());
	}

	/** Change le statut si la transition est permise, et l'inscrit dans l'historique. */
	public void changeStatus(OrderStatus newStatus, User changedBy) {
		if (!status.canChangeTo(newStatus)) {
			throw new ConflictException("INVALID_STATUS_TRANSITION",
					"Une commande ne peut pas passer de " + status + " à " + newStatus + ".");
		}
		history.add(new OrderStatusHistory(this, status, newStatus, changedBy));
		status = newStatus;
	}

	public Long getId() {
		return id;
	}

	public String getReference() {
		return reference;
	}

	public User getCustomer() {
		return customer;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public String getShippingCity() {
		return shippingCity;
	}

	public String getShippingPostalCode() {
		return shippingPostalCode;
	}

	public String getShippingCountry() {
		return shippingCountry;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public List<OrderStatusHistory> getHistory() {
		return history;
	}
}
