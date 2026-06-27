package com.techstore.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techstore.dto.AddCartItemRequest;
import com.techstore.dto.CartResponse;
import com.techstore.entity.Cart;
import com.techstore.entity.CartItem;
import com.techstore.entity.Product;
import com.techstore.exception.BusinessRuleException;
import com.techstore.exception.ResourceNotFoundException;
import com.techstore.mapper.CartMapper;
import com.techstore.repository.CartRepository;
import com.techstore.repository.ProductRepository;

@Service
@Transactional
public class CartService {

	private final CartRepository cartRepository;
	private final ProductRepository productRepository;
	private final InventoryService inventoryService;
	private final CartMapper cartMapper;

	public CartService(
			CartRepository cartRepository,
			ProductRepository productRepository,
			InventoryService inventoryService,
			CartMapper cartMapper) {
		this.cartRepository = cartRepository;
		this.productRepository = productRepository;
		this.inventoryService = inventoryService;
		this.cartMapper = cartMapper;
	}

	public CartResponse addItem(Long userId, AddCartItemRequest request) {
		Cart cart = getOrCreateCart(userId);
		Product product = productRepository.findById(request.productId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Product not found with id: " + request.productId()));

		int newQuantity = cart.getItems().stream()
				.filter(item -> item.getProduct().getId().equals(product.getId()))
				.findFirst()
				.map(item -> item.getQuantity() + request.quantity())
				.orElse(request.quantity());

		inventoryService.ensureAvailable(product.getId(), newQuantity);

		CartItem existingItem = cart.getItems().stream()
				.filter(item -> item.getProduct().getId().equals(product.getId()))
				.findFirst()
				.orElse(null);

		if (existingItem != null) {
			existingItem.setQuantity(newQuantity);
		} else {
			CartItem cartItem = new CartItem();
			cartItem.setProduct(product);
			cartItem.setQuantity(request.quantity());
			cart.addItem(cartItem);
		}

		return cartMapper.toResponse(cartRepository.save(cart));
	}

	@Transactional(readOnly = true)
	public CartResponse getCart(Long userId) {
		Cart cart = cartRepository.findByUserId(userId)
				.orElseGet(() -> emptyCart(userId));
		return cartMapper.toResponse(cart);
	}

	public CartResponse removeItem(Long userId, Long productId) {
		Cart cart = cartRepository.findByUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));

		CartItem itemToRemove = cart.getItems().stream()
				.filter(item -> item.getProduct().getId().equals(productId))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException(
						"Product %d not found in cart for user %d".formatted(productId, userId)));

		cart.removeItem(itemToRemove);
		return cartMapper.toResponse(cartRepository.save(cart));
	}

	public Cart getCartForCheckout(Long userId) {
		Cart cart = cartRepository.findByUserId(userId).orElse(null);
		if (cart == null || cart.getItems().isEmpty()) {
			throw new BusinessRuleException("Cannot checkout an empty cart");
		}
		return cart;
	}

	void clearCart(Cart cart) {
		cart.getItems().clear();
		cartRepository.save(cart);
	}

	private Cart getOrCreateCart(Long userId) {
		return cartRepository.findByUserId(userId)
				.orElseGet(() -> {
					Cart cart = new Cart();
					cart.setUserId(userId);
					return cartRepository.save(cart);
				});
	}

	private Cart emptyCart(Long userId) {
		Cart cart = new Cart();
		cart.setUserId(userId);
		return cart;
	}

}