package com.ecommerce.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.TestData;
import com.ecommerce.cart.dto.AddCartItemRequest;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartItemRepository;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

	private final User customer = TestData.customer(1);

	@Mock
	private CartItemRepository cartItemRepository;
	@Mock
	private ProductRepository productRepository;
	@Mock
	private UserRepository userRepository;
	@InjectMocks
	private CartService cartService;

	@Test
	void totalsAreComputedFromProductPrices() {
		when(cartItemRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(
				List.of(item(1, TestData.product(1, "19.99", 10), 3), item(2, TestData.product(2, "100.00", 1), 1)));

		var cart = cartService.getCart(1L);

		assertThat(cart.items().getFirst().subtotal()).isEqualByComparingTo("59.97");
		assertThat(cart.totalAmount()).isEqualByComparingTo("159.97");
		assertThat(cart.totalQuantity()).isEqualTo(4);
	}

	@Test
	void itemIsFlaggedWhenStockNoLongerCoversQuantity() {
		when(cartItemRepository.findByUserIdOrderByIdAsc(1L))
				.thenReturn(List.of(item(1, TestData.product(1, "10.00", 2), 3)));

		assertThat(cartService.getCart(1L).items().getFirst().available()).isFalse();
	}

	@Test
	void addingTheSameProductSumsQuantities() {
		Product product = TestData.product(1, "10.00", 5);
		CartItem existing = item(1, product, 2);
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(cartItemRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.of(existing));

		cartService.addItem(1L, new AddCartItemRequest(1L, 3));

		assertThat(existing.getQuantity()).isEqualTo(5);
	}

	@Test
	void quantityAlreadyInCartCountsAgainstStock() {
		Product product = TestData.product(1, "10.00", 5);
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(cartItemRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.of(item(1, product, 3)));

		assertThatThrownBy(() -> cartService.addItem(1L, new AddCartItemRequest(1L, 3)))
				.isInstanceOf(ConflictException.class);
		verify(cartItemRepository, never()).save(any());
	}

	@Test
	void inactiveProductCannotBeAdded() {
		Product product = TestData.product(1, "10.00", 5);
		product.setActive(false);
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		assertThatThrownBy(() -> cartService.addItem(1L, new AddCartItemRequest(1L, 1)))
				.isInstanceOf(ConflictException.class);
	}

	@Test
	void anotherCustomersItemIsNotFound() {
		when(cartItemRepository.findByIdAndUserId(7L, 1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> cartService.updateItem(1L, 7L, 1)).isInstanceOf(NotFoundException.class);
	}

	private CartItem item(long id, Product product, int quantity) {
		return TestData.withId(new CartItem(customer, product, quantity), id);
	}
}
