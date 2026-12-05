package com.shoestore.controller;

import com.shoestore.dto.*;
import com.shoestore.entity.User;
import com.shoestore.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(user, request));
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.getCart(user));
    }

    @PutMapping("/update")
    public ResponseEntity<CartResponse> updateCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateCartRequest request) {
        return ResponseEntity.ok(cartService.updateCartItem(user, request));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<CartResponse> removeCartItem(
            @AuthenticationPrincipal User user,
            @RequestParam Integer cartItemId) {
        return ResponseEntity.ok(cartService.removeCartItem(user, cartItemId));
    }

    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<CartResponse> removeCartItemPath(
            @AuthenticationPrincipal User user,
            @PathVariable Integer cartItemId) {
        return ResponseEntity.ok(cartService.removeCartItem(user, cartItemId));
    }

    @GetMapping("/count")
    public ResponseEntity<CartCountResponse> getCartCount(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.getCartCount(user));
    }
}
