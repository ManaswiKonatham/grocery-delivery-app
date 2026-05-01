package com.grocery.repository;

import com.grocery.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Get all cart items for a user
    List<Cart> findByUserId(Long userId);

    // Find specific cart item for user and product
    Optional<Cart> findByUserIdAndProductId(Long userId, Long productId);

    // Delete all cart items for a user
    void deleteByUserId(Long userId);
}