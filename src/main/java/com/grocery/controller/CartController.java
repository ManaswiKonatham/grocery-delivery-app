package com.grocery.controller;

import com.grocery.dto.CartDTO;
import com.grocery.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping
    public ResponseEntity<CartDTO> addToCart(
            @Valid @RequestBody CartDTO cartDTO) {
        CartDTO savedCart = cartService.addToCart(cartDTO);
        return new ResponseEntity<>(savedCart, HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartDTO>> getCartByUserId(
            @PathVariable Long userId) {
        return new ResponseEntity<>(
                cartService.getCartByUserId(userId), HttpStatus.OK);
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<String> removeFromCart(
            @PathVariable Long cartId) {
        cartService.removeFromCart(cartId);
        return new ResponseEntity<>(
                "Item removed from cart", HttpStatus.OK);
    }

    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<String> clearCart(
            @PathVariable Long userId) {
        cartService.clearCart(userId);
        return new ResponseEntity<>(
                "Cart cleared successfully", HttpStatus.OK);
    }
}