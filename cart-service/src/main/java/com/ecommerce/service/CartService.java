package com.ecommerce.service;

import com.ecommerce.client.ProductClient;
import com.ecommerce.client.UserClient;
import com.ecommerce.dto.*;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.exception.CartItemNotFoundException;
import com.ecommerce.exception.CartNotFoundException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import feign.FeignException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final UserClient userClient;

    private final ProductClient productClient;

    public CartItemResponse addItemToCart(
            @Valid CreateCartItemRequest createCartItemRequest,
            String loggedInEmail) {

        // 1. Get user details
        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);
        Long userId = user.getId();

        // 2. Fetch product details
        ProductLookupResponse product;


        try {
            product = productClient.getProductById(
                    createCartItemRequest.getProductId()
            );
        } catch (FeignException.NotFound ex) {
            throw new ProductNotFoundException(
                    "Product not found with id: "
                            + createCartItemRequest.getProductId()
            );
        }

        // 3. Find existing cart or create a new cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createCart(userId));

        // 4. Check whether the product already exists in the cart
        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(
                        cart.getId(),
                        createCartItemRequest.getProductId()
                )
                .orElse(null);

        // 5. Calculate the final quantity
        int finalQuantity;

        if (cartItem != null) {
            finalQuantity = cartItem.getQuantity()
                    + createCartItemRequest.getQuantity();
        } else {
            finalQuantity = createCartItemRequest.getQuantity();
        }

        // 6. Check available product stock
        if (finalQuantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available quantity: "
                            + product.getStockQuantity()
            );
        }

        // 7. Update existing cart item or create a new one
        if (cartItem != null) {
            cartItem.setQuantity(finalQuantity);
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .productId(createCartItemRequest.getProductId())
                    .quantity(finalQuantity)
                    .build();
        }

        // 8. Save cart item
        CartItem savedCartItem = cartItemRepository.save(cartItem);

        // 9. Return cart item response
        return CartItemResponse.builder()
                .id(savedCartItem.getId())
                .productId(savedCartItem.getProductId())
                .quantity(savedCartItem.getQuantity())
                .build();
    }

    public CartResponse getCartItems(String loggedInEmail) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        Long userId = user.getId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartItemNotFoundException("not found"));

       List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

       List<CartItemResponse> cartItemResponses = cartItems.stream()
               .map(item -> CartItemResponse.builder()
                       .id(item.getId())
                       .productId(item.getProductId())
                       .quantity(item.getQuantity())
                       .build())
               .toList();

    return CartResponse.builder()
               .id(cart.getId())
               .items(cartItemResponses)
               .build();

    }

    public CartItemResponse updateCartItemQuantity(@Valid UpdateCartItemRequest updateCartItemRequest, Long itemId, String loggedInEmail) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        Long userId = user.getId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new CartNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new CartItemNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new CartItemNotFoundException("Cart item not found");
        }

        cartItem.setQuantity(updateCartItemRequest.getQuantity());

        CartItem updatedItem = cartItemRepository.save(cartItem);

        return CartItemResponse.builder()
                .id(updatedItem.getId())
                .productId(updatedItem.getProductId())
                .quantity(updatedItem.getQuantity())
                .build();



    }


    public void deleteCartItem(@Valid Long itemId, String loggedInEmail) {

        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);

        Long userId = user.getId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new CartNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new CartItemNotFoundException("Cart item not found"));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new CartItemNotFoundException("Cart item not found");
        }

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void deleteAllCartItem(String loggedInEmail) {
        UserLookupResponse user = userClient.getUserByEmail(loggedInEmail);
        Long userId = user.getId();
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));
        cartItemRepository.deleteAllByCartId(cart.getId());
    }


    private Cart createCart(Long userId) {
        Cart cart = Cart.builder()
                .userId(userId)
                .build();
        return cartRepository.save(cart);
    }



}
