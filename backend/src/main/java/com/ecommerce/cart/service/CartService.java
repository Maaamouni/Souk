package com.ecommerce.cart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.cart.dto.AddCartItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.mapper.CartMapper;
import com.ecommerce.cart.repository.CartItemRepository;
import com.ecommerce.common.exception.NotFoundException;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class CartService {

	private final CartItemRepository cartItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;

	public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository,
			UserRepository userRepository) {
		this.cartItemRepository = cartItemRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
	}

	public CartResponse getCart(Long userId) {
		return CartMapper.toResponse(cartItemRepository.findByUserIdOrderByIdAsc(userId));
	}

	/** Si le produit est déjà dans le panier, la quantité s'ajoute à celle existante. */
	@Transactional
	public CartResponse addItem(Long userId, AddCartItemRequest request) {
		Product product = productRepository.findById(request.productId())
				.orElseThrow(() -> new NotFoundException("Produit introuvable."));
		CartItem item = cartItemRepository.findByUserIdAndProductId(userId, product.getId())
				.orElseGet(() -> new CartItem(userRepository.getReferenceById(userId), product, 0));
		int quantity = item.getQuantity() + request.quantity();
		product.checkAvailable(quantity);
		item.setQuantity(quantity);
		cartItemRepository.save(item);
		return getCart(userId);
	}

	@Transactional
	public CartResponse updateItem(Long userId, Long itemId, int quantity) {
		CartItem item = findOwnedItem(userId, itemId);
		item.getProduct().checkAvailable(quantity);
		item.setQuantity(quantity);
		return getCart(userId);
	}

	@Transactional
	public CartResponse removeItem(Long userId, Long itemId) {
		cartItemRepository.delete(findOwnedItem(userId, itemId));
		return getCart(userId);
	}

	private CartItem findOwnedItem(Long userId, Long itemId) {
		return cartItemRepository.findByIdAndUserId(itemId, userId)
				.orElseThrow(() -> new NotFoundException("Article introuvable dans le panier."));
	}
}
