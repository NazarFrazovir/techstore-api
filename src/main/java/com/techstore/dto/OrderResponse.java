package com.techstore.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.techstore.entity.OrderStatus;

public record OrderResponse(
		Long id,
		Long userId,
		OrderStatus status,
		BigDecimal totalAmount,
		List<OrderItemResponse> items,
		Instant createdAt,
		Instant updatedAt) {
}