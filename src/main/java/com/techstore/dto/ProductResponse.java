package com.techstore.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
		Long id,
		String name,
		String brand,
		Long categoryId,
		String categoryName,
		String categorySlug,
		BigDecimal price,
		int stockQuantity,
		String specifications,
		Instant createdAt,
		Instant updatedAt) {
}