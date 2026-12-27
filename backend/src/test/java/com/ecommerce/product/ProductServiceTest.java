package com.ecommerce.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce.TestData;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.order.entity.OrderStatus;
import com.ecommerce.order.repository.OrderItemRepository;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	private static final ProductRequest REQUEST = new ProductRequest("Théière", "En laiton", new BigDecimal("349.00"),
			"/images/t.svg", 10, true);

	@Mock
	private ProductRepository productRepository;
	@Mock
	private OrderItemRepository orderItemRepository;
	@InjectMocks
	private ProductService productService;

	@Test
	void sixthProductIsAcceptedAndLockIsTakenBeforeCounting() {
		when(productRepository.count()).thenReturn(5L);
		when(productRepository.save(any())).thenAnswer(call -> call.getArgument(0));

		assertThat(productService.create(REQUEST).name()).isEqualTo("Théière");

		var order = inOrder(productRepository);
		order.verify(productRepository).lockProductCreation();
		order.verify(productRepository).count();
	}

	@Test
	void seventhProductIsRejected() {
		when(productRepository.count()).thenReturn(6L);

		assertThatThrownBy(() -> productService.create(REQUEST)).isInstanceOf(ConflictException.class);
		verify(productRepository, never()).save(any());
	}

	@Test
	void updateReplacesFields() {
		when(productRepository.findAllForUpdate(List.of(1L))).thenReturn(List.of(TestData.product(1, "10.00", 1)));

		var response = productService.update(1L, REQUEST);

		assertThat(response.price()).isEqualByComparingTo("349.00");
		assertThat(response.stockQuantity()).isEqualTo(10);
	}

	@Test
	void updateOfUnknownProductIsNotFound() {
		when(productRepository.findAllForUpdate(List.of(1L))).thenReturn(List.of());

		assertThatThrownBy(() -> productService.update(1L, REQUEST)).isInstanceOf(NotFoundException.class);
	}

	@Test
	void deleteIsRefusedWhenProductIsInAnOngoingOrder() {
		Product product = TestData.product(1, "10.00", 1);
		when(productRepository.findAllForUpdate(List.of(1L))).thenReturn(List.of(product));
		when(orderItemRepository.existsByProductIdAndOrderStatusIn(1L, OrderStatus.IN_PROGRESS_STATUSES))
				.thenReturn(true);

		assertThatThrownBy(() -> productService.delete(1L)).isInstanceOf(ConflictException.class);
		verify(productRepository, never()).delete(any());
	}

	@Test
	void deleteIsAllowedOtherwise() {
		Product product = TestData.product(1, "10.00", 1);
		when(productRepository.findAllForUpdate(List.of(1L))).thenReturn(List.of(product));

		productService.delete(1L);

		verify(productRepository).delete(product);
	}
}
