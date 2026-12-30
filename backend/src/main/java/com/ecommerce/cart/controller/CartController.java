package com.ecommerce.cart.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.cart.dto.AddCartItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.UpdateCartItemRequest;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.security.AuthenticatedUser;

import jakarta.validation.Valid;

/** Chaque appel renvoie le panier complet, recalculé par le serveur. */
@RestController
@RequestMapping("/api/cart")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	CartResponse get(@AuthenticationPrincipal AuthenticatedUser user) {
		return cartService.getCart(user.id());
	}

	@PostMapping("/items")
	CartResponse add(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody AddCartItemRequest request) {
		return cartService.addItem(user.id(), request);
	}

	@PatchMapping("/items/{itemId}")
	CartResponse update(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long itemId,
			@Valid @RequestBody UpdateCartItemRequest request) {
		return cartService.updateItem(user.id(), itemId, request.quantity());
	}

	@DeleteMapping("/items/{itemId}")
	CartResponse remove(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long itemId) {
		return cartService.removeItem(user.id(), itemId);
	}
}
