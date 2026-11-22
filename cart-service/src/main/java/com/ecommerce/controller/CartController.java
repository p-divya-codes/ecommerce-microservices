package com.ecommerce.controller;

import com.ecommerce.dto.CartItemResponse;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.dto.CreateCartItemRequest;
import com.ecommerce.dto.UpdateCartItemRequest;
import com.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addItemToCart(@Valid @RequestBody CreateCartItemRequest createCartItemRequest,
                                                          Authentication authentication) {

         return ResponseEntity
                 .status(HttpStatus.CREATED)
                 .body(cartService.addItemToCart(createCartItemRequest, authentication.getName()));
    }

    @GetMapping("/items")
    public ResponseEntity<CartResponse> getCartItems(Authentication authentication) {

        return ResponseEntity.ok(cartService.getCartItems(authentication.getName()));
    }

    @PatchMapping("/items/{itemId}")
    public ResponseEntity<CartItemResponse> updateCartItemQuantity(@Valid @RequestBody UpdateCartItemRequest updateCartItemRequest,
                                                                        @PathVariable Long itemId,
                                                                        Authentication authentication) {

        return ResponseEntity.ok(cartService.updateCartItemQuantity(updateCartItemRequest,itemId,authentication.getName()));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteCartItem(@Valid @PathVariable Long itemId,
                                               Authentication authentication) {

        cartService.deleteCartItem(itemId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping()
    public ResponseEntity<Void> deleteAllCartItem(Authentication authentication) {
        cartService.deleteAllCartItem(authentication.getName());
        return ResponseEntity.noContent().build();
    }

}
