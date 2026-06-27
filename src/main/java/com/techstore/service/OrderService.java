package com.techstore.service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techstore.dto.OrderResponse;
import com.techstore.dto.UpdateOrderStatusRequest;
import com.techstore.entity.Cart;
import com.techstore.entity.CartItem;
import com.techstore.entity.Order;
import com.techstore.entity.OrderItem;
import com.techstore.entity.OrderStatus;
import com.techstore.exception.BusinessRuleException;
import com.techstore.exception.InvalidOrderStatusException;
import com.techstore.exception.ResourceNotFoundException;
import com.techstore.mapper.OrderMapper;
import com.techstore.repository.OrderRepository;

@Service
@Transactional
public class OrderService {

	private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

	static {
		ALLOWED_TRANSITIONS.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED));
		ALLOWED_TRANSITIONS.put(OrderStatus.PAID, EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED));
		ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, EnumSet.of(OrderStatus.DELIVERED));
		ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, EnumSet.noneOf(OrderStatus.class));
		ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
	}

	private final OrderRepository orderRepository;
	private final CartService cartService;
	private final InventoryService inventoryService;
	private final OrderMapper orderMapper;

	public OrderService(
			OrderRepository orderRepository,
			CartService cartService,
			InventoryService inventoryService,
			OrderMapper orderMapper) {
		this.orderRepository = orderRepository;
		this.cartService = cartService;
		this.inventoryService = inventoryService;
		this.orderMapper = orderMapper;
	}

	public OrderResponse checkout(Long userId) {
		Cart cart = cartService.getCartForCheckout(userId);

		Order order = new Order();
		order.setUserId(userId);
		order.setStatus(OrderStatus.PENDING);

		BigDecimal totalAmount = BigDecimal.ZERO;

		for (CartItem cartItem : cart.getItems()) {
			inventoryService.reserveStock(cartItem.getProduct().getId(), cartItem.getQuantity());

			BigDecimal unitPrice = cartItem.getProduct().getPrice();
			BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
			totalAmount = totalAmount.add(lineTotal);

			OrderItem orderItem = new OrderItem();
			orderItem.setProduct(cartItem.getProduct());
			orderItem.setProductName(cartItem.getProduct().getName());
			orderItem.setQuantity(cartItem.getQuantity());
			orderItem.setUnitPrice(unitPrice);
			orderItem.setLineTotal(lineTotal);
			order.addItem(orderItem);
		}

		order.setTotalAmount(totalAmount);
		Order savedOrder = orderRepository.save(order);
		cartService.clearCart(cart);

		return orderMapper.toResponse(savedOrder);
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrder(Long id) {
		return orderMapper.toResponse(findOrderOrThrow(id));
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByUserId(Long userId) {
		return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
				.map(orderMapper::toResponse)
				.toList();
	}

	public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
		Order order = findOrderOrThrow(id);
		OrderStatus currentStatus = order.getStatus();
		OrderStatus newStatus = request.status();

		if (currentStatus == newStatus) {
			return orderMapper.toResponse(order);
		}

		Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of());
		if (!allowed.contains(newStatus)) {
			throw new InvalidOrderStatusException(
					"Cannot transition order from %s to %s".formatted(currentStatus, newStatus));
		}

		if (newStatus == OrderStatus.CANCELLED && shouldRestoreStock(currentStatus)) {
			for (OrderItem item : order.getItems()) {
				inventoryService.restoreStock(item.getProduct().getId(), item.getQuantity());
			}
		}

		order.setStatus(newStatus);
		return orderMapper.toResponse(orderRepository.save(order));
	}

	private boolean shouldRestoreStock(OrderStatus currentStatus) {
		return currentStatus == OrderStatus.PENDING || currentStatus == OrderStatus.PAID;
	}

	private Order findOrderOrThrow(Long id) {
		return orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
	}

}