package com.techstore.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techstore.dto.CategoryResponse;
import com.techstore.repository.CategoryRepository;

@Service
@Transactional(readOnly = true)
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	public List<CategoryResponse> getAllCategories() {
		return categoryRepository.findAll().stream()
				.map(category -> new CategoryResponse(
						category.getId(),
						category.getName(),
						category.getSlug()))
				.toList();
	}

}