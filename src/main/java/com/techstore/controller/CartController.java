package com.techstore.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.techstore.dto.AddCartItemRequest;
import com.techstore.dto.CartResponse;
import com.techstore.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@PostMapping("/{userId}/items")
	@ResponseStatus(HttpStatus.CREATED)
	public CartResponse addItem(
			@PathVariable Long userId,
			@Valid @RequestBody AddCartItemRequest request) {
		return cartService.addItem(userId, request);
	}

	@GetMapping("/{userId}")
	public CartResponse getCart(@PathVariable Long userId) {
		return cartService.getCart(userId);
	}

	@DeleteMapping("/{userId}/items/{productId}")
	public CartResponse removeItem(
			@PathVariable Long userId,
			@PathVariable Long productId) {
		return cartService.removeItem(userId, productId);
	}

}