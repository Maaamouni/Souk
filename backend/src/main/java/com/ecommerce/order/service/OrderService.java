package com.ecommerce.order.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartItemRepository;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.common.response.PageResponse;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.OrderSummaryResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class OrderService {

	private final OrderRepository orderRepository;
	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final OrderReferenceGenerator referenceGenerator;

	public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository,
			ProductRepository productRepository, UserRepository userRepository,
			OrderReferenceGenerator referenceGenerator) {
		this.orderRepository = orderRepository;
		this.cartItemRepository = cartItemRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
		this.referenceGenerator = referenceGenerator;
	}

	/**
	 * Transforme le panier en commande. Tout se passe dans une seule transaction :
	 * si un produit manque, rien n'est enregistré et aucun stock n'est touché.
	 */
	@Transactional
	public OrderResponse createFromCart(Long customerId, CreateOrderRequest request) {
		List<CartItem> cartItems = cartItemRepository.findByUserIdForUpdate(customerId);
		if (cartItems.isEmpty()) {
			throw new ConflictException("EMPTY_CART", "Votre panier est vide.");
		}
		Map<Long, Product> products = lockProducts(cartItems.stream().map(item -> item.getProduct().getId()).toList());

		Order order = new Order(referenceGenerator.next(), findUser(customerId), request.shippingAddress().trim(),
				request.shippingCity().trim(), request.shippingPostalCode().trim(), request.shippingCountry().trim());
		for (CartItem cartItem : cartItems) {
			Product product = products.get(cartItem.getProduct().getId());
			product.removeFromStock(cartItem.getQuantity());
			order.addItem(product, cartItem.getQuantity());
		}
		cartItemRepository.deleteAll(cartItems);
		return OrderMapper.toResponse(orderRepository.save(order));
	}

	public List<OrderSummaryResponse> getCustomerOrders(Long customerId) {
		return orderRepository.findByCustomerIdOrderByIdDesc(customerId).stream().map(OrderMapper::toSummary).toList();
	}

	public OrderResponse getCustomerOrder(Long customerId, Long orderId) {
		return orderRepository.findByIdAndCustomerId(orderId, customerId).map(OrderMapper::toResponse)
				.orElseThrow(OrderService::notFound);
	}

	/** Le client peut annuler tant que la boutique n'a pas confirmé la commande. */
	@Transactional
	public OrderResponse cancelByCustomer(Long customerId, Long orderId) {
		Order order = orderRepository.findByIdForUpdate(orderId)
				.filter(found -> found.getCustomer().getId().equals(customerId)).orElseThrow(OrderService::notFound);
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new ConflictException("ORDER_NOT_CANCELLABLE",
					"Cette commande est déjà prise en charge. Contactez le support pour l'annuler.");
		}
		return changeStatus(order, OrderStatus.CANCELLED, order.getCustomer());
	}

	public PageResponse<OrderSummaryResponse> search(String reference, OrderStatus status, Long customerId, int page,
			int size) {
		return PageResponse.of(
				orderRepository.search(reference.trim(), status, customerId, PageResponse.newestFirst(page, size)),
				OrderMapper::toSummary);
	}

	public OrderResponse getOrder(Long orderId) {
		return orderRepository.findById(orderId).map(OrderMapper::toResponse).orElseThrow(OrderService::notFound);
	}

	@Transactional
	public OrderResponse updateStatus(Long adminId, Long orderId, OrderStatus newStatus) {
		Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow(OrderService::notFound);
		return changeStatus(order, newStatus, findUser(adminId));
	}

	private OrderResponse changeStatus(Order order, OrderStatus newStatus, User changedBy) {
		order.changeStatus(newStatus, changedBy);
		if (newStatus == OrderStatus.CANCELLED) {
			returnItemsToStock(order);
		}
		return OrderMapper.toResponse(order);
	}

	private void returnItemsToStock(Order order) {
		List<OrderItem> items = order.getItems().stream().filter(item -> item.getProduct() != null).toList();
		Map<Long, Product> products = lockProducts(items.stream().map(item -> item.getProduct().getId()).toList());
		items.forEach(item -> products.get(item.getProduct().getId()).returnToStock(item.getQuantity()));
	}

	private Map<Long, Product> lockProducts(List<Long> productIds) {
		return productRepository.findAllForUpdate(productIds).stream()
				.collect(Collectors.toMap(Product::getId, Function.identity()));
	}

	private User findUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
	}

	private static NotFoundException notFound() {
		return new NotFoundException("Commande introuvable.");
	}
}
