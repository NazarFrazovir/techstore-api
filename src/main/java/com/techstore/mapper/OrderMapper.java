package com.techstore.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.techstore.dto.OrderItemResponse;
import com.techstore.dto.OrderResponse;
import com.techstore.entity.Order;
import com.techstore.entity.OrderItem;

@Component
public class OrderMapper {

	public OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(this::toItemResponse)
				.toList();
		return new OrderResponse(
				order.getId(),
				order.getUserId(),
				order.getStatus(),
				order.getTotalAmount(),
				items,
				order.getCreatedAt(),
				order.getUpdatedAt());
	}

	private OrderItemResponse toItemResponse(OrderItem item) {
		return new OrderItemResponse(
				item.getProduct().getId(),
				item.getProductName(),
				item.getQuantity(),
				item.getUnitPrice(),
				item.getLineTotal());
	}

}