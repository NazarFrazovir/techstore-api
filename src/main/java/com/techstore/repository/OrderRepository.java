package com.techstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.techstore.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = { "items", "items.product" })
	Optional<Order> findById(Long id);

	@EntityGraph(attributePaths = { "items", "items.product" })
	List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

}