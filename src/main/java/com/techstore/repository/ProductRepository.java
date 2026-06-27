package com.techstore.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.techstore.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	@Query("""
			SELECT p FROM Product p
			JOIN p.category c
			WHERE (:categorySlug IS NULL OR c.slug = :categorySlug)
			  AND (:brand IS NULL OR LOWER(p.brand) = LOWER(:brand))
			""")
	Page<Product> findFiltered(
			@Param("categorySlug") String categorySlug,
			@Param("brand") String brand,
			Pageable pageable);

}