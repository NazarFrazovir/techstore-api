package com.techstore.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techstore.entity.Product;
import com.techstore.exception.InsufficientStockException;
import com.techstore.exception.ResourceNotFoundException;
import com.techstore.repository.ProductRepository;

@Service
@Transactional
public class InventoryService {

	private final ProductRepository productRepository;

	public InventoryService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public void reserveStock(Long productId, int quantity) {
		Product product = productRepository.findByIdForUpdate(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

		if (product.getStockQuantity() < quantity) {
			throw new InsufficientStockException(
					"Insufficient stock for product '%s'. Available: %d, requested: %d"
							.formatted(product.getName(), product.getStockQuantity(), quantity));
		}

		product.setStockQuantity(product.getStockQuantity() - quantity);
	}

	public void restoreStock(Long productId, int quantity) {
		Product product = productRepository.findByIdForUpdate(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
		product.setStockQuantity(product.getStockQuantity() + quantity);
	}

	@Transactional(readOnly = true)
	public void ensureAvailable(Long productId, int quantity) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

		if (product.getStockQuantity() < quantity) {
			throw new InsufficientStockException(
					"Insufficient stock for product '%s'. Available: %d, requested: %d"
							.formatted(product.getName(), product.getStockQuantity(), quantity));
		}
	}

}