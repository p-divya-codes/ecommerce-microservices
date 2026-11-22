package com.ecommerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound
            (UserNotFoundException userNotFoundException){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(userNotFoundException.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> handleProductNotFound
            (ProductNotFoundException productNotFoundException ){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(productNotFoundException.getMessage());
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<String> handleCartNotFound
            (CartNotFoundException cartNotFoundException ){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(cartNotFoundException.getMessage());
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ResponseEntity<String> handleCartItemNotFound
            (CartItemNotFoundException cartItemNotFoundException ){

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(cartItemNotFoundException.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<String> handleInsufficientStock(
            InsufficientStockException insufficientStockException) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(insufficientStockException.getMessage());
    }

}
