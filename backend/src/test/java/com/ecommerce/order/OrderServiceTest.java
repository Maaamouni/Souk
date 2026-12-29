package com.ecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.TestData;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartItemRepository;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderReferenceGenerator;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	private static final CreateOrderRequest ADDRESS = new CreateOrderRequest("12 rue des Orangers", "Rabat", "10000",
			"Maroc");

	private final User customer = TestData.customer(1);
	private final User admin = TestData.admin(2);
	private final Product product = TestData.product(10, "50.00", 5);

	@Mock
	private OrderRepository orderRepository;
	@Mock
	private CartItemRepository cartItemRepository;
	@Mock
	private ProductRepository productRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private OrderReferenceGenerator referenceGenerator;
	@InjectMocks
	private OrderService orderService;

	@BeforeEach
	void setUp() {
		lenient().when(referenceGenerator.next()).thenReturn("CMD-TEST");
		lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
		lenient().when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
		lenient().when(productRepository.findAllForUpdate(anyCollection())).thenReturn(List.of(product));
		lenient().when(orderRepository.save(any())).thenAnswer(call -> call.getArgument(0));
	}

	@Test
	void orderIsCreatedFromCartWithSnapshotsAndStockUpdate() {
		List<CartItem> cart = List.of(new CartItem(customer, product, 2));
		when(cartItemRepository.findByUserIdForUpdate(1L)).thenReturn(cart);

		var order = orderService.createFromCart(1L, ADDRESS);

		assertThat(order.reference()).isEqualTo("CMD-TEST");
		assertThat(order.status()).isEqualTo(OrderStatus.PENDING);
		assertThat(order.totalAmount()).isEqualByComparingTo("100.00");
		assertThat(order.items().getFirst().productName()).isEqualTo("Produit 10");
		assertThat(order.history()).hasSize(1);
		assertThat(product.getStockQuantity()).isEqualTo(3);
		verify(cartItemRepository).deleteAll(cart);
	}

	@Test
	void emptyCartCannotBeOrdered() {
		when(cartItemRepository.findByUserIdForUpdate(1L)).thenReturn(List.of());

		assertThatThrownBy(() -> orderService.createFromCart(1L, ADDRESS)).isInstanceOf(ConflictException.class);
	}

	@Test
	void orderIsRefusedWhenStockIsTooLow() {
		when(cartItemRepository.findByUserIdForUpdate(1L)).thenReturn(List.of(new CartItem(customer, product, 6)));

		assertThatThrownBy(() -> orderService.createFromCart(1L, ADDRESS)).isInstanceOf(ConflictException.class);
		verify(orderRepository, never()).save(any());
		assertThat(product.getStockQuantity()).isEqualTo(5);
	}

	@Test
	void orderIsRefusedWhenProductBecameInactive() {
		product.setActive(false);
		when(cartItemRepository.findByUserIdForUpdate(1L)).thenReturn(List.of(new CartItem(customer, product, 1)));

		assertThatThrownBy(() -> orderService.createFromCart(1L, ADDRESS)).isInstanceOf(ConflictException.class);
	}

	@Test
	void changingProductDoesNotChangePastOrder() {
		Order order = existingOrder(2);
		product.update("Nouveau nom", "x", new BigDecimal("999.00"), null, 5, true);
		when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

		var response = orderService.getOrder(100L);

		assertThat(response.items().getFirst().productName()).isEqualTo("Produit 10");
		assertThat(response.totalAmount()).isEqualByComparingTo("100.00");
	}

	@Test
	void customerCancellationReturnsStock() {
		when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(existingOrder(2)));

		assertThat(orderService.cancelByCustomer(1L, 100L).status()).isEqualTo(OrderStatus.CANCELLED);
		assertThat(product.getStockQuantity()).isEqualTo(7);
	}

	@Test
	void customerCannotCancelConfirmedOrder() {
		Order order = existingOrder(1);
		order.changeStatus(OrderStatus.CONFIRMED, admin);
		when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(order));

		assertThatThrownBy(() -> orderService.cancelByCustomer(1L, 100L)).isInstanceOf(ConflictException.class);
	}

	@Test
	void customerCannotCancelSomeoneElsesOrder() {
		when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(existingOrder(1)));

		assertThatThrownBy(() -> orderService.cancelByCustomer(99L, 100L)).isInstanceOf(NotFoundException.class);
	}

	@Test
	void adminStatusChangeIsRecordedInHistory() {
		when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(existingOrder(1)));

		var response = orderService.updateStatus(2L, 100L, OrderStatus.CONFIRMED);

		assertThat(response.history()).hasSize(2);
		assertThat(response.history().getLast().previousStatus()).isEqualTo(OrderStatus.PENDING);
		assertThat(response.history().getLast().newStatus()).isEqualTo(OrderStatus.CONFIRMED);
	}

	@Test
	void forbiddenTransitionIsRejected() {
		when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(existingOrder(1)));

		assertThatThrownBy(() -> orderService.updateStatus(2L, 100L, OrderStatus.DELIVERED))
				.isInstanceOf(ConflictException.class);
	}

	private Order existingOrder(int quantity) {
		Order order = TestData.withId(new Order("CMD-1", customer, "Rue", "Rabat", "10000", "Maroc"), 100);
		order.addItem(product, quantity);
		return order;
	}
}
