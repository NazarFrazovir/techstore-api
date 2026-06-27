package com.techstore.dto;

import java.math.BigDecimal;

public record CartItemResponse(
		Long productId,
		String productName,
		String brand,
		int quantity,
		BigDecimal unitPrice,
		BigDecimal lineTotal) {
}