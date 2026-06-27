package com.techstore.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.techstore.dto.CartItemResponse;
import com.techstore.dto.CartResponse;
import com.techstore.entity.Cart;
import com.techstore.entity.CartItem;

@Component
public class CartMapper {

	public CartResponse toResponse(Cart cart) {
		List<CartItemResponse> items = cart.getItems().stream()
				.map(this::toItemResponse)
				.toList();
		BigDecimal total = items.stream()
				.map(CartItemResponse::lineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return new CartResponse(cart.getUserId(), items, total);
	}

	private CartItemResponse toItemResponse(CartItem item) {
		BigDecimal lineTotal = item.getProduct().getPrice()
				.multiply(BigDecimal.valueOf(item.getQuantity()));
		return new CartItemResponse(
				item.getProduct().getId(),
				item.getProduct().getName(),
				item.getProduct().getBrand(),
				item.getQuantity(),
				item.getProduct().getPrice(),
				lineTotal);
	}

}