package com.grocery.service;

import com.grocery.dto.OrderDTO;
import com.grocery.dto.OrderItemDTO;
import com.grocery.entity.*;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // Place order from cart
    @Transactional
    public OrderDTO placeOrder(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + userId));

        List<Cart> cartItems = cartRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException(
                "Cart is empty for user: " + userId);
        }

        // Create order
        Order order = new Order();
        order.setUser(user);

        // Calculate total amount
        BigDecimal totalAmount = cartItems.stream()
                .map(cart -> cart.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(cart.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Create order items from cart
        List<OrderItem> orderItems = cartItems.stream()
                .map(cart -> {
                    OrderItem item = new OrderItem();
                    item.setOrder(savedOrder);
                    item.setProduct(cart.getProduct());
                    item.setQuantity(cart.getQuantity());
                    item.setPrice(cart.getProduct().getPrice());
                    return item;
                })
                .collect(Collectors.toList());

        orderItemRepository.saveAll(orderItems);

        // Clear cart after order placed
        cartRepository.deleteByUserId(userId);

        return mapToOrderDTO(savedOrder, orderItems);
    }

    // Get all orders for a user
    public List<OrderDTO> getOrdersByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + userId));

        return orderRepository.findByUserId(userId)
                .stream()
                .map(order -> {
                    List<OrderItem> items = orderItemRepository
                            .findByOrderId(order.getId());
                    return mapToOrderDTO(order, items);
                })
                .collect(Collectors.toList());
    }

    // Helper method to map Order to OrderDTO
    private OrderDTO mapToOrderDTO(Order order, List<OrderItem> items) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());

        List<OrderItemDTO> itemDTOs = items.stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    itemDTO.setId(item.getId());
                    itemDTO.setOrderId(order.getId());
                    itemDTO.setProductId(item.getProduct().getId());
                    itemDTO.setProductName(item.getProduct().getName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    return itemDTO;
                })
                .collect(Collectors.toList());

        dto.setOrderItems(itemDTOs);
        return dto;
    }
}