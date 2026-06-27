package com.techstore.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
		@NotBlank @Size(max = 200) String name,
		@NotBlank @Size(max = 100) String brand,
		@NotNull Long categoryId,
		@NotNull @DecimalMin(value = "0.01") BigDecimal price,
		@NotNull @Min(0) Integer stockQuantity,
		@Size(max = 2000) String specifications) {
}