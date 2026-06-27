package com.techstore.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techstore.dto.CreateProductRequest;
import com.techstore.dto.ProductResponse;
import com.techstore.dto.UpdateProductRequest;
import com.techstore.entity.Category;
import com.techstore.entity.Product;
import com.techstore.exception.ResourceNotFoundException;
import com.techstore.mapper.ProductMapper;
import com.techstore.repository.CategoryRepository;
import com.techstore.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final ProductMapper productMapper;

	public ProductService(
			ProductRepository productRepository,
			CategoryRepository categoryRepository,
			ProductMapper productMapper) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
		this.productMapper = productMapper;
	}

	@Transactional(readOnly = true)
	public Page<ProductResponse> getProducts(String categorySlug, String brand, Pageable pageable) {
		String normalizedCategory = normalizeFilter(categorySlug);
		String normalizedBrand = normalizeFilter(brand);
		return productRepository.findFiltered(normalizedCategory, normalizedBrand, pageable)
				.map(productMapper::toResponse);
	}

	@Transactional(readOnly = true)
	public ProductResponse getProduct(Long id) {
		return productMapper.toResponse(findProductOrThrow(id));
	}

	public ProductResponse createProduct(CreateProductRequest request) {
		Category category = findCategoryOrThrow(request.categoryId());
		Product product = new Product();
		applyRequest(product, request.name(), request.brand(), category,
				request.price(), request.stockQuantity(), request.specifications());
		return productMapper.toResponse(productRepository.save(product));
	}

	public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
		Product product = findProductOrThrow(id);
		Category category = findCategoryOrThrow(request.categoryId());
		applyRequest(product, request.name(), request.brand(), category,
				request.price(), request.stockQuantity(), request.specifications());
		return productMapper.toResponse(productRepository.save(product));
	}

	public void deleteProduct(Long id) {
		Product product = findProductOrThrow(id);
		productRepository.delete(product);
	}

	private Product findProductOrThrow(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
	}

	private Category findCategoryOrThrow(Long id) {
		return categoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
	}

	private void applyRequest(
			Product product,
			String name,
			String brand,
			Category category,
			java.math.BigDecimal price,
			int stockQuantity,
			String specifications) {
		product.setName(name);
		product.setBrand(brand);
		product.setCategory(category);
		product.setPrice(price);
		product.setStockQuantity(stockQuantity);
		product.setSpecifications(specifications);
	}

	private String normalizeFilter(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

}