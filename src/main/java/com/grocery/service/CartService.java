package com.grocery.service;

import com.grocery.dto.CartDTO;
import com.grocery.entity.Cart;
import com.grocery.entity.Product;
import com.grocery.entity.User;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.CartRepository;
import com.grocery.repository.ProductRepository;
import com.grocery.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Add item to cart
    public CartDTO addToCart(CartDTO cartDTO) {
        User user = userRepository.findById(cartDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + cartDTO.getUserId()));

        Product product = productRepository.findById(cartDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Product not found with id: " + cartDTO.getProductId()));

        // If product already in cart — update quantity
        Optional<Cart> existingCart = cartRepository
                .findByUserIdAndProductId(
                    cartDTO.getUserId(), 
                    cartDTO.getProductId());

        Cart cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
            cart.setQuantity(cart.getQuantity() + cartDTO.getQuantity());
        } else {
            cart = new Cart();
            cart.setUser(user);
            cart.setProduct(product);
            cart.setQuantity(cartDTO.getQuantity());
        }

        Cart savedCart = cartRepository.save(cart);

        CartDTO responseDTO = new CartDTO();
        responseDTO.setId(savedCart.getId());
        responseDTO.setUserId(savedCart.getUser().getId());
        responseDTO.setProductId(savedCart.getProduct().getId());
        responseDTO.setQuantity(savedCart.getQuantity());
        return responseDTO;
    }

    // Get cart by user ID
    public List<CartDTO> getCartByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + userId));

        return cartRepository.findByUserId(userId)
                .stream()
                .map(cart -> {
                    CartDTO dto = new CartDTO();
                    dto.setId(cart.getId());
                    dto.setUserId(cart.getUser().getId());
                    dto.setProductId(cart.getProduct().getId());
                    dto.setQuantity(cart.getQuantity());
                    dto.setPrice(cart.getProduct().getPrice());
                    dto.setProductName(cart.getProduct().getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // Remove item from cart
    public void removeFromCart(Long cartId) {
        cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Cart item not found with id: " + cartId));
        cartRepository.deleteById(cartId);
    }

    // Clear entire cart for a user
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }
}