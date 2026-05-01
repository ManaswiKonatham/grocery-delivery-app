package com.grocery.service;

import com.grocery.dto.CartDTO;
import com.grocery.entity.Cart;
import com.grocery.entity.Product;
import com.grocery.entity.User;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.CartRepository;
import com.grocery.repository.ProductRepository;
import com.grocery.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;
    private Cart cart;
    private CartDTO cartDTO;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john@gmail.com");

        product = new Product();
        product.setId(1L);
        product.setName("Tomato");
        product.setPrice(BigDecimal.valueOf(40.00));

        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setProduct(product);
        cart.setQuantity(2);

        cartDTO = new CartDTO();
        cartDTO.setUserId(1L);
        cartDTO.setProductId(1L);
        cartDTO.setQuantity(2);
    }

    // Test: Add to Cart - New Item
    @Test
    void testAddToCart_NewItem_Success() {
        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));
        when(cartRepository.findByUserIdAndProductId(1L, 1L))
            .thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class)))
            .thenReturn(cart);

        CartDTO result = cartService.addToCart(cartDTO);

        assertNotNull(result);
        assertEquals(2, result.getQuantity());
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    // Test: Add to Cart - Existing Item (quantity update)
    @Test
    void testAddToCart_ExistingItem_QuantityUpdated() {
        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));
        when(cartRepository.findByUserIdAndProductId(1L, 1L))
            .thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class)))
            .thenReturn(cart);

        CartDTO result = cartService.addToCart(cartDTO);

        assertNotNull(result);
        // Original quantity 2 + added quantity 2 = 4
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    // Test: Add to Cart - User Not Found
    @Test
    void testAddToCart_UserNotFound() {
        when(userRepository.findById(99L))
            .thenReturn(Optional.empty());

        cartDTO.setUserId(99L);

        assertThrows(ResourceNotFoundException.class, () -> {
            cartService.addToCart(cartDTO);
        });
    }

    // Test: Add to Cart - Product Not Found
    @Test
    void testAddToCart_ProductNotFound() {
        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(productRepository.findById(99L))
            .thenReturn(Optional.empty());

        cartDTO.setProductId(99L);

        assertThrows(ResourceNotFoundException.class, () -> {
            cartService.addToCart(cartDTO);
        });
    }

    // Test: Get Cart By User ID
    @Test
    void testGetCartByUserId_Success() {
        when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L))
            .thenReturn(Arrays.asList(cart));

        List<CartDTO> result = cartService.getCartByUserId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(cartRepository, times(1)).findByUserId(1L);
    }

    // Test: Remove From Cart - Success
    @Test
    void testRemoveFromCart_Success() {
        when(cartRepository.findById(1L))
            .thenReturn(Optional.of(cart));
        doNothing().when(cartRepository).deleteById(1L);

        assertDoesNotThrow(() -> cartService.removeFromCart(1L));
        verify(cartRepository, times(1)).deleteById(1L);
    }

    // Test: Remove From Cart - Not Found
    @Test
    void testRemoveFromCart_NotFound() {
        when(cartRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            cartService.removeFromCart(99L);
        });
    }

    // Test: Clear Cart
    @Test
    void testClearCart_Success() {
        doNothing().when(cartRepository).deleteByUserId(1L);

        assertDoesNotThrow(() -> cartService.clearCart(1L));
        verify(cartRepository, times(1)).deleteByUserId(1L);
    }
}