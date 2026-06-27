package com.techstore.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.techstore.entity.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Product p WHERE p.id = :id")
	Optional<Product> findByIdForUpdate(@Param("id") Long id);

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