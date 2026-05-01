package com.grocery.repository;

import com.grocery.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Get all orders for a user
    List<Order> findByUserId(Long userId);

    // Get orders by status
    List<Order> findByStatus(String status);
}