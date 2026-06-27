package com.techstore.mapper;

import org.springframework.stereotype.Component;

import com.techstore.dto.ProductResponse;
import com.techstore.entity.Product;

@Component
public class ProductMapper {

	public ProductResponse toResponse(Product product) {
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getBrand(),
				product.getCategory().getId(),
				product.getCategory().getName(),
				product.getCategory().getSlug(),
				product.getPrice(),
				product.getStockQuantity(),
				product.getSpecifications(),
				product.getCreatedAt(),
				product.getUpdatedAt());
	}

}